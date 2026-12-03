package com.teamon5.livepick.couponissue.application.dto;

import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserCouponSummaryResult(
    UUID userCouponUuid,
    UUID shopId,
    CouponSnapshot coupon,
    UserCouponStatus status,
    LocalDateTime issuedAt,
    LocalDateTime expiresAt,
    Boolean usable,
    BigDecimal expectedDiscountAmount) {

  public static UserCouponSummaryResult of(UserCoupon userCoupon, LocalDateTime now,
      BigDecimal orderAmount) {
    CouponSnapshot coupon = userCoupon.getCouponSnapshot();
    return new UserCouponSummaryResult(userCoupon.getUserCouponUuid(), userCoupon.getShopId(),
        coupon, userCoupon.statusAt(now), userCoupon.getIssuedAt(), userCoupon.getExpiresAt(),
        orderAmount == null ? null : coupon.isApplicableTo(orderAmount),
        orderAmount == null ? null : coupon.discountFor(orderAmount));
  }
}
