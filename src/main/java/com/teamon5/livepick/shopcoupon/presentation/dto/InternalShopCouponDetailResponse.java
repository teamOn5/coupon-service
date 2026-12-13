package com.teamon5.livepick.shopcoupon.presentation.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record InternalShopCouponDetailResponse(
    UUID shopCouponId,
    UUID shopId,
    CouponType couponType,
    Integer unlockViewerCount,
    String couponName,
    String couponDescription,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    Integer totalQuantity,
    int issuedQuantity,
    int perUserLimit,
    LocalDateTime startAt,
    LocalDateTime endAt,
    boolean isActive,
    boolean soldOut) {

  public static InternalShopCouponDetailResponse from(ShopCouponDetailResult result) {
    CouponResult coupon = result.coupon();
    return new InternalShopCouponDetailResponse(result.shopCouponUuid(), result.shopId(),
        result.couponType(), result.unlockViewerCount(), coupon.name(), coupon.description(),
        coupon.discountType(), coupon.discountAmount(), coupon.discountRate(),
        coupon.maxDiscountAmount(), coupon.minimumOrderAmount(), result.totalQuantity(),
        result.issuedQuantity(), result.perUserLimit(), result.startAt(), result.endAt(),
        result.active(), result.soldOut());
  }
}
