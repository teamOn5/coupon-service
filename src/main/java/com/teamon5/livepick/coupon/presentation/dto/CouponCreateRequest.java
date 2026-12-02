package com.teamon5.livepick.coupon.presentation.dto;

import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CouponCreateRequest(
    @NotBlank @Size(max = 100) String couponName,
    @Size(max = 500) String couponDescription,
    @NotNull DiscountType discountType,
    @Positive @Digits(integer = 10, fraction = 2) BigDecimal discountAmount,
    @DecimalMin(value = "0", inclusive = false) @DecimalMax("100")
    @Digits(integer = 3, fraction = 2) BigDecimal discountRate,
    @Positive @Digits(integer = 10, fraction = 2) BigDecimal maxDiscountAmount,
    @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal minimumOrderAmount) {

  public CouponCreateCommand toCommand() {
    return new CouponCreateCommand(couponName, couponDescription, discountType, discountAmount,
        discountRate, maxDiscountAmount, minimumOrderAmount);
  }
}
