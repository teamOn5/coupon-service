package com.teamon5.livepick.coupon.application.dto;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import java.util.List;
import java.util.UUID;

public record CouponSearchCondition(
    List<UUID> couponUuids,
    DiscountType discountType,
    String keyword,
    int page,
    int size) {
}
