package com.teamon5.livepick.couponissue.application.dto;

import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record UserCouponSearchCondition(
    UUID userId,
    UUID shopId,
    UserCouponStatus status,
    BigDecimal orderAmount,
    int page,
    int size) {
}
