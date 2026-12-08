package com.teamon5.livepick.shopcoupon.application.dto;

import java.time.LocalDateTime;

public record ShopCouponUpdateCommand(
    String couponName,
    String couponDescription,
    Integer totalQuantity,
    Integer perUserLimit,
    LocalDateTime startAt,
    LocalDateTime endAt,
    Boolean active,
    boolean hasImmutableFields) {

  public boolean hasDetailChanges() {
    return couponName != null || couponDescription != null;
  }
}
