package com.teamon5.livepick.coupon.presentation.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record CouponUpdateRequest(
    @Size(max = 100) String couponName,
    @Size(max = 500) String couponDescription,
    DiscountType discountType,
    @Positive @Digits(integer = 10, fraction = 2) BigDecimal discountAmount,
    @DecimalMin(value = "0", inclusive = false) @DecimalMax("100")
    @Digits(integer = 3, fraction = 2) BigDecimal discountRate,
    @Positive @Digits(integer = 10, fraction = 2) BigDecimal maxDiscountAmount,
    @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal minimumOrderAmount) {

  // 오타나 수정할 수 없는 필드를 무시하면 수정된 줄 알 수 있어 거부한다.
  @JsonAnySetter
  void rejectUnknownField(String field, Object value) {
    throw new IllegalArgumentException("수정할 수 없는 필드입니다: " + field);
  }

  public CouponUpdateCommand toCommand(UUID couponUuid) {
    return new CouponUpdateCommand(couponUuid, couponName, couponDescription, discountType,
        discountAmount, discountRate, maxDiscountAmount, minimumOrderAmount);
  }
}
