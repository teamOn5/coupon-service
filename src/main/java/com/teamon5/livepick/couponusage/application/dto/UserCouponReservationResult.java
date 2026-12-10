package com.teamon5.livepick.couponusage.application.dto;

import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserCouponReservationResult(
    UUID userCouponUuid,
    UserCouponStatus status,
    BigDecimal discountAmount,
    LocalDateTime reservedAt) {

  public static UserCouponReservationResult of(UserCoupon userCoupon, BigDecimal discountAmount) {
    return new UserCouponReservationResult(userCoupon.getUserCouponUuid(), userCoupon.getStatus(),
        discountAmount, userCoupon.getReservedAt());
  }
}
