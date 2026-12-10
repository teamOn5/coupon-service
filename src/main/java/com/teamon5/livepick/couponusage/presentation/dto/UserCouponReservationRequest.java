package com.teamon5.livepick.couponusage.presentation.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record UserCouponReservationRequest(
    @NotNull UUID orderId,
    @NotNull UUID userId,
    @NotNull UUID shopId,
    @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal orderAmount) {
}
