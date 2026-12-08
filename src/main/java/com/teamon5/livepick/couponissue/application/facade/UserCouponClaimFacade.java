package com.teamon5.livepick.couponissue.application.facade;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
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
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCouponClaimFacade {

  private final ShopCouponQueryService shopCouponQueryService;
  private final ShopCouponCommandService shopCouponCommandService;
  private final CouponQueryService couponQueryService;
  private final UserCouponCommandService userCouponCommandService;

  // 수량 UPDATE가 쇼핑몰 쿠폰 행을 잠가 같은 쿠폰의 발급을 직렬화한다. 인당 발급 수는 그 뒤에 읽어야 하므로
  // READ COMMITTED로 실행해 앞선 트랜잭션의 커밋 결과를 보게 한다(REPEATABLE READ는 첫 읽기 시점의 스냅샷을 쓴다).
  @Transactional(isolation = Isolation.READ_COMMITTED)
  public UserCouponClaimResult claimGeneralCoupon(UUID userId, UUID shopCouponUuid) {
    validateLoggedIn(userId);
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
