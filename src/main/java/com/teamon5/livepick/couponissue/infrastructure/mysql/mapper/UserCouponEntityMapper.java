package com.teamon5.livepick.couponissue.infrastructure.mysql.mapper;

import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;

public final class UserCouponEntityMapper {

  private UserCouponEntityMapper() {
  }

  public static UserCouponEntity toEntity(UserCoupon userCoupon) {
    CouponSnapshot snapshot = userCoupon.getCouponSnapshot();
    return new UserCouponEntity(userCoupon.getId(), userCoupon.getUserCouponUuid(),
        userCoupon.getShopCouponId(), userCoupon.getUserId(), userCoupon.getShopId(),
        snapshot.name(), snapshot.description(), snapshot.discountType(),
        snapshot.discountAmount(), snapshot.discountRate(), snapshot.maxDiscountAmount(),
        snapshot.minimumOrderAmount(), userCoupon.getStatus(), userCoupon.getSource(),
        userCoupon.getLiveId(), userCoupon.getIssueRequestId(), userCoupon.getOrderId(),
        userCoupon.getIssuedAt(), userCoupon.getExpiresAt(), userCoupon.getReservedAt(),
        userCoupon.getUsedAt(), userCoupon.getUpdatedAt());
  }

  public static UserCoupon toDomain(UserCouponEntity entity) {
    return UserCoupon.restore(entity.getId(), entity.getUserCouponUuid(),
        entity.getShopCouponId(), entity.getUserId(), entity.getShopId(), toSnapshot(entity),
        entity.getStatus(), entity.getSource(), entity.getLiveId(), entity.getIssueRequestId(),
        entity.getOrderId(), entity.getIssuedAt(), entity.getExpiresAt(),
        entity.getReservedAt(), entity.getUsedAt(), entity.getUpdatedAt());
  }

  private static CouponSnapshot toSnapshot(UserCouponEntity entity) {
    return new CouponSnapshot(entity.getCouponName(), entity.getCouponDescription(),
        entity.getDiscountType(), entity.getDiscountAmount(), entity.getDiscountRate(),
        entity.getMaxDiscountAmount(), entity.getMinimumOrderAmount());
  }
}
