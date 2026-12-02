package com.teamon5.livepick.coupon.presentation.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CouponDetailResponse(
    UUID couponId,
    String couponName,
    String couponDescription,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static CouponDetailResponse from(CouponResult result) {
    return new CouponDetailResponse(result.couponUuid(), result.name(), result.description(),
        result.discountType(), result.discountAmount(), result.discountRate(),
        result.maxDiscountAmount(), result.minimumOrderAmount(), result.createdAt(),
        result.updatedAt());
  }
}
