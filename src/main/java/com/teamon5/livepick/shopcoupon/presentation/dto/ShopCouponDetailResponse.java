package com.teamon5.livepick.shopcoupon.presentation.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShopCouponDetailResponse(
    UUID shopCouponId,
    UUID couponId,
    CouponType couponType,
    String couponName,
    String couponDescription,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    Integer unlockViewerCount,
    Integer totalQuantity,
    int issuedQuantity,
    int perUserLimit,
    LocalDateTime startAt,
    LocalDateTime endAt,
    boolean isActive,
    ShopCouponStatus status,
    LocalDateTime createdAt) {

  public static ShopCouponDetailResponse from(ShopCouponDetailResult result) {
    CouponResult coupon = result.coupon();
    return new ShopCouponDetailResponse(result.shopCouponUuid(), coupon.couponUuid(),
        result.couponType(), coupon.name(), coupon.description(), coupon.discountType(),
        coupon.discountAmount(), coupon.discountRate(), coupon.maxDiscountAmount(),
        coupon.minimumOrderAmount(), result.unlockViewerCount(), result.totalQuantity(),
        result.issuedQuantity(), result.perUserLimit(), result.startAt(), result.endAt(),
        result.active(), result.status(), result.createdAt());
  }
}
