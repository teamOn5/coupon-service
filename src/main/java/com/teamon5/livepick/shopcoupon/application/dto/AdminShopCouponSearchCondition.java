package com.teamon5.livepick.shopcoupon.application.dto;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import java.util.UUID;

public record AdminShopCouponSearchCondition(
    UUID shopId,
    CouponType couponType,
    ShopCouponStatus status,
    String keyword,
    boolean includeDeleted,
    int page,
    int size) {
}
