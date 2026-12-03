package com.teamon5.livepick.shopcoupon.application.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShopCouponDetailResult(
    UUID shopCouponUuid,
    CouponType couponType,
    Integer unlockViewerCount,
    Integer totalQuantity,
    int issuedQuantity,
    int perUserLimit,
    LocalDateTime startAt,
    LocalDateTime endAt,
    boolean active,
    ShopCouponStatus status,
    LocalDateTime createdAt,
    CouponResult coupon) {

  public static ShopCouponDetailResult of(ShopCoupon shopCoupon, CouponResult coupon) {
    return new ShopCouponDetailResult(shopCoupon.getShopCouponUuid(), shopCoupon.getCouponType(),
        shopCoupon.getUnlockViewerCount(), shopCoupon.getTotalQuantity(),
        shopCoupon.getIssuedQuantity(), shopCoupon.getPerUserLimit(), shopCoupon.getStartAt(),
        shopCoupon.getEndAt(), shopCoupon.isActive(), shopCoupon.getStatus(),
        shopCoupon.getCreatedAt(), coupon);
  }
}
