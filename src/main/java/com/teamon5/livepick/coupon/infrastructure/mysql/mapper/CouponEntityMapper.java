package com.teamon5.livepick.coupon.infrastructure.mysql.mapper;

import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;

public final class CouponEntityMapper {

  private CouponEntityMapper() {
  }

  public static CouponEntity toEntity(Coupon coupon) {
    return new CouponEntity(coupon.getId(), coupon.getCouponUuid(), coupon.getName(),
        coupon.getDescription(), coupon.getDiscountType(), coupon.getDiscountAmount(),
        coupon.getDiscountRate(), coupon.getMaxDiscountAmount(), coupon.getMinimumOrderAmount(),
        coupon.getCreatedAt(), coupon.getUpdatedAt());
  }

  public static Coupon toDomain(CouponEntity entity) {
    return Coupon.restore(entity.getId(), entity.getCouponUuid(), entity.getName(),
        entity.getDescription(), entity.getDiscountType(), entity.getDiscountAmount(),
        entity.getDiscountRate(), entity.getMaxDiscountAmount(), entity.getMinimumOrderAmount(),
        entity.getCreatedAt(), entity.getUpdatedAt());
  }
}
