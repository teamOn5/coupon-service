package com.teamon5.livepick.couponissue.presentation.dto;

import com.teamon5.livepick.couponissue.application.dto.UserCouponClaimResult;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserCouponClaimResponse(
    UUID userCouponId,
    UUID shopCouponId,
    String couponName,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    UserCouponStatus status,
    LocalDateTime issuedAt,
    LocalDateTime expiresAt) {

  public static UserCouponClaimResponse from(UserCouponClaimResult result) {
    return new UserCouponClaimResponse(result.userCouponUuid(), result.shopCouponUuid(),
        result.coupon().name(), result.coupon().discountType(), result.coupon().discountAmount(),
        result.coupon().discountRate(), result.coupon().maxDiscountAmount(),
        result.coupon().minimumOrderAmount(), result.status(), result.issuedAt(),
        result.expiresAt());
  }
}
