package com.teamon5.livepick.shopcoupon.application.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.time.LocalDateTime;
import java.util.UUID;

public record AdminShopCouponSummaryResult(
    UUID shopCouponUuid,
    UUID shopId,
    CouponType couponType,
    Integer unlockViewerCount,
    Integer totalQuantity,
    int issuedQuantity,
    LocalDateTime startAt,
    LocalDateTime endAt,
    ShopCouponStatus status,
    LocalDateTime deletedAt,
    CouponResult coupon) {

  public static AdminShopCouponSummaryResult of(ShopCoupon shopCoupon, CouponResult coupon) {
    return new AdminShopCouponSummaryResult(shopCoupon.getShopCouponUuid(), shopCoupon.getShopId(),
        shopCoupon.getCouponType(), shopCoupon.getUnlockViewerCount(),
        shopCoupon.getTotalQuantity(), shopCoupon.getIssuedQuantity(), shopCoupon.getStartAt(),
        shopCoupon.getEndAt(), shopCoupon.getStatus(), shopCoupon.getDeletedAt(), coupon);
  }
}
