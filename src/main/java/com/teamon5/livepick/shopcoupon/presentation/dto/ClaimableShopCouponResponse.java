package com.teamon5.livepick.shopcoupon.presentation.dto;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ClaimableShopCouponResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimableShopCouponResponse(
    UUID shopCouponId,
    String couponName,
    String couponDescription,
    DiscountType discountType,
    BigDecimal discountAmount,
    BigDecimal discountRate,
    BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount,
    LocalDateTime endAt,
    boolean soldOut,
    boolean isClaimed) {

  public static ClaimableShopCouponResponse from(ClaimableShopCouponResult result) {
    CouponResult coupon = result.coupon();
    return new ClaimableShopCouponResponse(result.shopCouponUuid(), coupon.name(),
        coupon.description(), coupon.discountType(), coupon.discountAmount(),
        coupon.discountRate(), coupon.maxDiscountAmount(), coupon.minimumOrderAmount(),
        result.endAt(), result.soldOut(), result.claimed());
  }
}
