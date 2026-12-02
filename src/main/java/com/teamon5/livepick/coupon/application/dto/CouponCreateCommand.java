package com.teamon5.livepick.coupon.application.dto;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import java.math.BigDecimal;

public record CouponCreateCommand(
    String name,
    String description,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount) {
}
