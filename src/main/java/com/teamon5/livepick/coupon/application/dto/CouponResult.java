package com.teamon5.livepick.coupon.application.dto;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CouponResult(
    UUID couponUuid,
    String name,
    String description,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static CouponResult from(Coupon coupon) {
    return new CouponResult(coupon.getCouponUuid(), coupon.getName(), coupon.getDescription(),
        coupon.getDiscountType(), coupon.getDiscountAmount(), coupon.getDiscountRate(),
        coupon.getMaxDiscountAmount(), coupon.getMinimumOrderAmount(), coupon.getCreatedAt(),
        coupon.getUpdatedAt());
  }
}
