package com.teamon5.livepick.couponusage.presentation.dto;

import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponusage.application.dto.UserCouponReservationResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserCouponReservationResponse(
    UUID userCouponId,
    UserCouponStatus status,
    BigDecimal discountAmount,
    LocalDateTime reservedAt) {

  public static UserCouponReservationResponse from(UserCouponReservationResult result) {
    return new UserCouponReservationResponse(result.userCouponUuid(), result.status(),
        result.discountAmount(), result.reservedAt());
  }
}
