package com.teamon5.livepick.shopcoupon.presentation.dto;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShopCouponCreateRequest(
    UUID couponId,
    @Size(max = 100) String couponName,
    @Size(max = 500) String couponDescription,
    DiscountType discountType,
    @Positive @Digits(integer = 10, fraction = 2) BigDecimal discountAmount,
    @DecimalMin(value = "0", inclusive = false) @DecimalMax("100")
    @Digits(integer = 3, fraction = 2) BigDecimal discountRate,
    @Positive @Digits(integer = 10, fraction = 2) BigDecimal maxDiscountAmount,
    @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal minimumOrderAmount,
    @NotNull CouponType couponType,
    @PositiveOrZero Integer unlockViewerCount,
    @Positive Integer totalQuantity,
    @Positive Integer perUserLimit,
    @NotNull LocalDateTime startAt,
    @NotNull LocalDateTime endAt) {

  public ShopCouponCreateCommand toCommand(UUID shopId) {
    return new ShopCouponCreateCommand(shopId, couponId, couponName, couponDescription,
        discountType, discountAmount, discountRate, maxDiscountAmount, minimumOrderAmount,
        couponType, unlockViewerCount, totalQuantity, perUserLimit, startAt, endAt);
  }
}
