package com.teamon5.livepick.couponissue.infrastructure.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.couponissue.application.client.ShopCouponIssueLock;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@ActiveProfiles("test")
@Testcontainers
class RedisShopCouponIssueLockTest {

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.0");

  @Container
  static GenericContainer<?> redis = new GenericContainer<>("redis:7")
      .withExposedPorts(6379);

  @DynamicPropertySource
  static void redisProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.redis.host", redis::getHost);
    registry.add("spring.data.redis.port", redis::getFirstMappedPort);
  }

  @Autowired
  private ShopCouponIssueLock shopCouponIssueLock;

  @Autowired
  private StringRedisTemplate redisTemplate;

  @Test
  void 작업이_정상_종료되면_락이_해제된다() {
    UUID shopCouponUuid = UUID.randomUUID();

    String result = shopCouponIssueLock.executeWithLock(lockKey(shopCouponUuid), () -> "완료");

    assertThat(result).isEqualTo("완료");
    assertThat(redisTemplate.hasKey(lockKey(shopCouponUuid))).isFalse();
  }

  @Test
  void 작업이_예외로_끝나도_락이_해제된다() {
    UUID shopCouponUuid = UUID.randomUUID();

    assertThatThrownBy(() -> shopCouponIssueLock.executeWithLock(lockKey(shopCouponUuid), () -> {
      throw new IllegalStateException("실패");
    })).isInstanceOf(IllegalStateException.class);

    assertThat(redisTemplate.hasKey(lockKey(shopCouponUuid))).isFalse();
  }

  @Test
  void 다른_요청이_락을_쥐고_있으면_대기_후_락_점유_오류로_실패한다() {
    UUID shopCouponUuid = UUID.randomUUID();
    redisTemplate.opsForValue().set(lockKey(shopCouponUuid), "other-owner",
        Duration.ofSeconds(30));

    assertThatThrownBy(
        () -> shopCouponIssueLock.executeWithLock(lockKey(shopCouponUuid), () -> "실행"))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(CouponIssueErrorCode.CLAIM_LOCK_BUSY);
    assertThat(redisTemplate.opsForValue().get(lockKey(shopCouponUuid)))
        .isEqualTo("other-owner");
  }

  private static String lockKey(UUID shopCouponUuid) {
    return "lock:shop-coupon:claim:" + shopCouponUuid;
  }
}
