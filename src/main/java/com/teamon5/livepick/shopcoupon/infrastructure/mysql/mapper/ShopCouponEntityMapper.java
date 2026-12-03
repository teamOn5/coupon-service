package com.teamon5.livepick.shopcoupon.infrastructure.mysql.mapper;

import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;

public final class ShopCouponEntityMapper {

  private ShopCouponEntityMapper() {
  }

  public static ShopCouponEntity toEntity(ShopCoupon shopCoupon) {
    return new ShopCouponEntity(shopCoupon.getId(), shopCoupon.getShopCouponUuid(),
        shopCoupon.getCouponId(), shopCoupon.getShopId(), shopCoupon.getCouponType(),
        shopCoupon.getUnlockViewerCount(), shopCoupon.getTotalQuantity(),
        shopCoupon.getIssuedQuantity(), shopCoupon.getPerUserLimit(), shopCoupon.getStartAt(),
        shopCoupon.getEndAt(), shopCoupon.isActive(), shopCoupon.getStatus(),
        shopCoupon.getCreatedAt(), shopCoupon.getUpdatedAt(), shopCoupon.getDeletedAt());
  }

  public static ShopCoupon toDomain(ShopCouponEntity entity) {
    return ShopCoupon.restore(entity.getId(), entity.getShopCouponUuid(), entity.getCouponId(),
        entity.getShopId(), entity.getCouponType(), entity.getUnlockViewerCount(),
        entity.getTotalQuantity(), entity.getIssuedQuantity(), entity.getPerUserLimit(),
        entity.getStartAt(), entity.getEndAt(), entity.isActive(), entity.getStatus(),
        entity.getCreatedAt(), entity.getUpdatedAt(), entity.getDeletedAt());
  }
}
