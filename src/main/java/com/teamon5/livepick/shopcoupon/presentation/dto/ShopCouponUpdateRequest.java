package com.teamon5.livepick.shopcoupon.presentation.dto;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponUpdateCommand;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// 수정할 수 없는 항목은 무시하지 않고 400으로 막기 위해 받아 둔다.
public record ShopCouponUpdateRequest(
    @Size(max = 100) String couponName,
    @Size(max = 500) String couponDescription,
    @Positive Integer totalQuantity,
    @Positive Integer perUserLimit,
    LocalDateTime startAt,
    LocalDateTime endAt,
    Boolean active,
    CouponType couponType,
    Integer unlockViewerCount,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount) {

  public ShopCouponUpdateCommand toCommand() {
    boolean hasImmutableFields = couponType != null || unlockViewerCount != null
        || discountType != null || discountAmount != null || discountRate != null
        || maxDiscountAmount != null || minimumOrderAmount != null;
    return new ShopCouponUpdateCommand(couponName, couponDescription, totalQuantity,
        perUserLimit, startAt, endAt, active, hasImmutableFields);
  }
}
