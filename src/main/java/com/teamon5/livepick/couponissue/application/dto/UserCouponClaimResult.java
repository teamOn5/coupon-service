package com.teamon5.livepick.couponissue.application.dto;

import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserCouponClaimResult(
    UUID userCouponUuid,
    UUID shopCouponUuid,
    CouponSnapshot coupon,
    UserCouponStatus status,
    LocalDateTime issuedAt,
    LocalDateTime expiresAt) {

  public static UserCouponClaimResult of(UserCoupon userCoupon, UUID shopCouponUuid) {
    return new UserCouponClaimResult(userCoupon.getUserCouponUuid(), shopCouponUuid,
        userCoupon.getCouponSnapshot(), userCoupon.getStatus(), userCoupon.getIssuedAt(),
        userCoupon.getExpiresAt());
  }
}
