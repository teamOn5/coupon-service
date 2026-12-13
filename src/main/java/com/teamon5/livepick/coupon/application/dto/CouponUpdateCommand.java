package com.teamon5.livepick.coupon.application.dto;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import java.math.BigDecimal;
import java.util.UUID;

public record CouponUpdateCommand(
    UUID couponUuid,
    String name,
    String description,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount) {

  public boolean hasDetailChanges() {
    return name != null || description != null || minimumOrderAmount != null;
  }

  public boolean hasDiscountChange() {
    return discountType != null || discountAmount != null || discountRate != null
        || maxDiscountAmount != null;
  }
}
