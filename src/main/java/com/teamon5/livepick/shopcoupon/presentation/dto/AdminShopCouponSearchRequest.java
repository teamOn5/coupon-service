package com.teamon5.livepick.shopcoupon.presentation.dto;

import com.msa.common.core.page.PageConstants;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;

public record AdminShopCouponSearchRequest(
    UUID shopId,
    CouponType couponType,
    ShopCouponStatus status,
    String keyword,
    Boolean includeDeleted,
    @Min(value = 0, message = "page는 0 이상이어야 합니다.")
    Integer page,
    @Min(value = 1, message = "size는 1 이상이어야 합니다.")
    @Max(value = PageConstants.MAX_SIZE, message = "size는 100 이하여야 합니다.")
    Integer size) {

  public AdminShopCouponSearchCondition toCondition() {
    return new AdminShopCouponSearchCondition(shopId, couponType, status, normalizeKeyword(),
        Boolean.TRUE.equals(includeDeleted),
        page == null ? PageConstants.DEFAULT_PAGE : page,
        size == null ? PageConstants.DEFAULT_SIZE : size);
  }

  private String normalizeKeyword() {
    return keyword == null || keyword.isBlank() ? null : keyword.strip();
  }
}
