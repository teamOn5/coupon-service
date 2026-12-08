package com.teamon5.livepick.couponissue.infrastructure.redis;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.couponissue.application.client.ShopCouponIssueLock;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

// 락 보유 시간(LEASE)은 트랜잭션 실행 시간보다 길어야 한다. 넘으면 다른 요청이 커밋 전 데이터를 볼 수 있다.
@Component
@RequiredArgsConstructor
public class RedisShopCouponIssueLock implements ShopCouponIssueLock {

  private static final Duration LEASE = Duration.ofSeconds(5);
  private static final Duration WAIT = Duration.ofSeconds(15);
  private static final Duration RETRY_INTERVAL = Duration.ofMillis(20);
  private static final RedisScript<Long> RELEASE_SCRIPT = RedisScript.of("""
      if redis.call('get', KEYS[1]) == ARGV[1] then
        return redis.call('del', KEYS[1])
      end
      return 0
      """, Long.class);

  private final StringRedisTemplate redisTemplate;

  @Override
  public <T> T executeWithLock(UUID shopCouponUuid, Supplier<T> action) {
    String key = "lock:shop-coupon:claim:" + shopCouponUuid;
    String token = UUID.randomUUID().toString();
    acquire(key, token);
    try {
      return action.get();
    } finally {
      redisTemplate.execute(RELEASE_SCRIPT, List.of(key), token);
    }
  }

  private void acquire(String key, String token) {
    long deadline = System.nanoTime() + WAIT.toNanos();
    while (!Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, token, LEASE))) {
      if (System.nanoTime() >= deadline) {
        throw new BusinessException(CouponIssueErrorCode.CLAIM_LOCK_BUSY);
      }
      pause();
    }
  }

  private void pause() {
    try {
      Thread.sleep(RETRY_INTERVAL.toMillis());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new BusinessException(CouponIssueErrorCode.CLAIM_LOCK_BUSY);
    }
  }
}
