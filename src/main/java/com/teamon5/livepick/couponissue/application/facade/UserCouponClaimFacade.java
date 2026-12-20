package com.teamon5.livepick.couponissue.application.facade;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.couponissue.application.client.ShopCouponIssueLock;
import com.teamon5.livepick.couponissue.application.dto.UserCouponClaimResult;
import com.teamon5.livepick.couponissue.application.service.UserCouponCommandService;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponCommandService;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class UserCouponClaimFacade {

  private final ShopCouponQueryService shopCouponQueryService;
  private final ShopCouponCommandService shopCouponCommandService;
  private final CouponQueryService couponQueryService;
  private final UserCouponCommandService userCouponCommandService;
  private final ShopCouponIssueLock shopCouponIssueLock;
  private final TransactionTemplate transactionTemplate;
  private final MeterRegistry meterRegistry;

  // 실험용 설정. COUPON: 쿠폰 단위 락(기존), COUPON_USER: 쿠폰+사용자 단위 락.
  // 재고는 DB 조건부 UPDATE가 보장하고, 사용자별 횟수는 같은 사용자의 요청이 같은 락을 써야 보장된다.
  // user_coupon에는 (쿠폰, 사용자) 유니크 제약이 없어서 이 락이 사용자별 중복을 막는 유일한 장치다.
  @Value("${coupon.claim.lock-scope:COUPON}")
  private String lockScope;

  // 실험용 설정. STOCK_FIRST(기존) 또는 STOCK_LAST(재고 UPDATE를 마지막에 두어 행 잠금 구간을 줄인다).
  private static final String STOCK_LAST = "STOCK_LAST";

  @Value("${coupon.claim.stock-update-order:STOCK_FIRST}")
  private String stockUpdateOrder;

  // 락은 트랜잭션 밖에서 잡고 커밋이 끝난 뒤에 푼다. 락을 먼저 얻은 뒤 트랜잭션을 열기 때문에
  // 앞선 요청의 커밋 결과를 항상 본다.
  public UserCouponClaimResult claimGeneralCoupon(UUID userId, UUID shopCouponUuid) {
    validateLoggedIn(userId);
    return shopCouponIssueLock.executeWithLock(lockKey(userId, shopCouponUuid),
        () -> timed("coupon.claim.tx.execute",
            () -> transactionTemplate.execute(status -> claimInTransaction(userId, shopCouponUuid))));
  }

  private String lockKey(UUID userId, UUID shopCouponUuid) {
    String base = "lock:shop-coupon:claim:" + shopCouponUuid;
    return "COUPON_USER".equals(lockScope) ? base + ":" + userId : base;
  }

  private UserCouponClaimResult claimInTransaction(UUID userId, UUID shopCouponUuid) {
    return timed("coupon.claim.transaction", () -> {
      LocalDateTime now = LocalDateTime.now();
      ShopCouponClaimTarget target = timed("coupon.claim.target",
          () -> shopCouponQueryService.getClaimTarget(shopCouponUuid, now));
      if (STOCK_LAST.equals(stockUpdateOrder)) {
        return claimStockLast(userId, target, now);
      }
      return claimStockFirst(userId, target, now);
    });
  }

  // 기존 순서: 재고 UPDATE(행 잠금) 후 정책 조회와 사용자 쿠폰 저장. 잠금이 커밋까지 길게 유지된다.
  private UserCouponClaimResult claimStockFirst(UUID userId, ShopCouponClaimTarget target,
      LocalDateTime now) {
    timedRun("coupon.claim.stock.update",
        () -> shopCouponCommandService.increaseIssuedQuantity(target.shopCouponId()));
    CouponResult coupon = timed("coupon.claim.policy.query",
        () -> couponQueryService.getCouponsByIds(List.of(target.couponId())).get(target.couponId()));
    UserCoupon userCoupon = timed("coupon.claim.user.claim",
        () -> userCouponCommandService.claim(userId, target, coupon, now));
    return UserCouponClaimResult.of(userCoupon, target.shopCouponUuid());
  }

  // 새 순서: 읽기와 사용자 쿠폰 저장을 먼저 하고 재고 UPDATE(행 잠금)를 마지막에 한다.
  // 재고가 없으면 SOLD_OUT 예외로 트랜잭션 전체가 롤백되므로 저장된 사용자 쿠폰도 남지 않는다.
  private UserCouponClaimResult claimStockLast(UUID userId, ShopCouponClaimTarget target,
      LocalDateTime now) {
    CouponResult coupon = timed("coupon.claim.policy.query",
        () -> couponQueryService.getCouponsByIds(List.of(target.couponId())).get(target.couponId()));
    UserCoupon userCoupon = timed("coupon.claim.user.claim",
        () -> userCouponCommandService.claim(userId, target, coupon, now));
    timedRun("coupon.claim.stock.update",
        () -> shopCouponCommandService.increaseIssuedQuantity(target.shopCouponId()));
    return UserCouponClaimResult.of(userCoupon, target.shopCouponUuid());
  }

  private <T> T timed(String name, Supplier<T> action) {
    return Timer.builder(name).register(meterRegistry).record(action);
  }

  private void timedRun(String name, Runnable action) {
    Timer.builder(name).register(meterRegistry).record(action);
  }

  private void validateLoggedIn(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }
}
