package com.teamon5.livepick.couponissue.application.dto;

import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import java.util.UUID;

public record UserCouponIssueResult(
    UserCoupon userCoupon,
    UUID shopCouponUuid,
    boolean firstIssue) {

  public static UserCouponIssueResult first(UserCoupon userCoupon, UUID shopCouponUuid) {
    return new UserCouponIssueResult(userCoupon, shopCouponUuid, true);
  }

  public static UserCouponIssueResult replay(UserCoupon userCoupon, UUID shopCouponUuid) {
    return new UserCouponIssueResult(userCoupon, shopCouponUuid, false);
  }
}
