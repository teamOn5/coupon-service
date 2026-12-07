package com.teamon5.livepick.shopcoupon.application.dto;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShopCouponCreateCommand(
    UUID shopId,
    UUID couponUuid,
    String couponName,
    String couponDescription,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    CouponType couponType,
    Integer unlockViewerCount,
    Integer totalQuantity,
    Integer perUserLimit,
    LocalDateTime startAt,
    LocalDateTime endAt) {

  public boolean hasDiscountCondition() {
    return discountType != null || discountAmount != null || discountRate != null
        || maxDiscountAmount != null;
  }
}
