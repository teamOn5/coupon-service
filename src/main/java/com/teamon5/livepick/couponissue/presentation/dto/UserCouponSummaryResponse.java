package com.teamon5.livepick.couponissue.presentation.dto;

import com.teamon5.livepick.couponissue.application.dto.UserCouponSummaryResult;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserCouponSummaryResponse(
    UUID userCouponId,
    UUID shopId,
    String couponName,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    UserCouponStatus status,
    LocalDateTime issuedAt,
    LocalDateTime expiresAt,
    Boolean usable,
    BigDecimal expectedDiscountAmount) {

  public static UserCouponSummaryResponse from(UserCouponSummaryResult result) {
    CouponSnapshot coupon = result.coupon();
    return new UserCouponSummaryResponse(result.userCouponUuid(), result.shopId(), coupon.name(),
        coupon.discountType(), coupon.discountAmount(), coupon.discountRate(),
        coupon.maxDiscountAmount(), coupon.minimumOrderAmount(), result.status(),
        result.issuedAt(), result.expiresAt(), result.usable(), result.expectedDiscountAmount());
  }
}
