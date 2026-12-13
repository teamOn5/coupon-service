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
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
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

  // 락은 트랜잭션 밖에서 잡고 커밋이 끝난 뒤에 푼다. 락을 먼저 얻은 뒤 트랜잭션을 열기 때문에
  // 앞선 요청의 커밋 결과를 항상 본다.
  public UserCouponClaimResult claimGeneralCoupon(UUID userId, UUID shopCouponUuid) {
    validateLoggedIn(userId);
    return shopCouponIssueLock.executeWithLock(shopCouponUuid,
        () -> transactionTemplate.execute(status -> claimInTransaction(userId, shopCouponUuid)));
  }

  private UserCouponClaimResult claimInTransaction(UUID userId, UUID shopCouponUuid) {
    LocalDateTime now = LocalDateTime.now();
    ShopCouponClaimTarget target = shopCouponQueryService.getClaimTarget(shopCouponUuid, now);
    shopCouponCommandService.increaseIssuedQuantity(target.shopCouponId());
    CouponResult coupon = couponQueryService.getCouponsByIds(List.of(target.couponId()))
        .get(target.couponId());
    UserCoupon userCoupon = userCouponCommandService.claim(userId, target, coupon, now);
    return UserCouponClaimResult.of(userCoupon, target.shopCouponUuid());
  }

  private void validateLoggedIn(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }
}
