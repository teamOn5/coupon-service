package com.teamon5.livepick.shopcoupon.application.dto;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShopCouponIssueTarget(
    Long shopCouponId,
    UUID shopCouponUuid,
    UUID shopId,
    Long couponId,
    CouponType couponType,
    int perUserLimit,
    LocalDateTime endAt) {

  public static ShopCouponIssueTarget of(ShopCoupon shopCoupon) {
    return new ShopCouponIssueTarget(shopCoupon.getId(), shopCoupon.getShopCouponUuid(),
        shopCoupon.getShopId(), shopCoupon.getCouponId(), shopCoupon.getCouponType(),
        shopCoupon.getPerUserLimit(), shopCoupon.getEndAt());
  }
}
