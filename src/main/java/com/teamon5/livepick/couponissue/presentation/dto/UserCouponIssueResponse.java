package com.teamon5.livepick.couponissue.presentation.dto;

import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueResult;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserCouponIssueResponse(
    UUID userCouponId,
    UUID shopCouponId,
    String couponName,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    UserCouponStatus status,
    IssueSource source,
    LocalDateTime issuedAt,
    LocalDateTime expiresAt) {

  public static UserCouponIssueResponse from(UserCouponIssueResult result) {
    UserCoupon userCoupon = result.userCoupon();
    CouponSnapshot snapshot = userCoupon.getCouponSnapshot();
    return new UserCouponIssueResponse(userCoupon.getUserCouponUuid(), result.shopCouponUuid(),
        snapshot.name(), snapshot.discountType(), snapshot.discountAmount(),
        snapshot.discountRate(), snapshot.maxDiscountAmount(), snapshot.minimumOrderAmount(),
        userCoupon.getStatus(), userCoupon.getSource(), userCoupon.getIssuedAt(),
        userCoupon.getExpiresAt());
  }
}
