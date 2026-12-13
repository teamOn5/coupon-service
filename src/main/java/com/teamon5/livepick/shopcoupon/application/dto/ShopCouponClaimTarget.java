package com.teamon5.livepick.shopcoupon.application.dto;

import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShopCouponClaimTarget(
    Long shopCouponId,
    UUID shopCouponUuid,
    UUID shopId,
    Long couponId,
    int perUserLimit,
    LocalDateTime endAt) {

  public static ShopCouponClaimTarget of(ShopCoupon shopCoupon) {
    return new ShopCouponClaimTarget(shopCoupon.getId(), shopCoupon.getShopCouponUuid(),
        shopCoupon.getShopId(), shopCoupon.getCouponId(), shopCoupon.getPerUserLimit(),
        shopCoupon.getEndAt());
  }
}
