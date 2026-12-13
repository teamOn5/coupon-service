package com.teamon5.livepick.shopcoupon.application.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimableShopCouponResult(
    UUID shopCouponUuid,
    LocalDateTime endAt,
    boolean soldOut,
    boolean claimed,
    CouponResult coupon) {

  public static ClaimableShopCouponResult of(ShopCoupon shopCoupon, CouponResult coupon,
      boolean claimed) {
    return new ClaimableShopCouponResult(shopCoupon.getShopCouponUuid(), shopCoupon.getEndAt(),
        shopCoupon.isSoldOut(), claimed, coupon);
  }
}
