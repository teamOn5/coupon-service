package com.teamon5.livepick.shopcoupon.presentation.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShopCouponSummaryResponse(
    UUID shopCouponId,
    UUID couponId,
    CouponType couponType,
    String couponName,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    Integer unlockViewerCount,
    Integer totalQuantity,
    int issuedQuantity,
    LocalDateTime startAt,
    LocalDateTime endAt,
    ShopCouponStatus status) {

  public static ShopCouponSummaryResponse from(ShopCouponSummaryResult result) {
    CouponResult coupon = result.coupon();
    return new ShopCouponSummaryResponse(result.shopCouponUuid(), coupon.couponUuid(),
        result.couponType(), coupon.name(), coupon.discountType(), coupon.discountAmount(),
        coupon.discountRate(), coupon.maxDiscountAmount(), coupon.minimumOrderAmount(),
        result.unlockViewerCount(), result.totalQuantity(), result.issuedQuantity(),
        result.startAt(), result.endAt(), result.status());
  }
}
