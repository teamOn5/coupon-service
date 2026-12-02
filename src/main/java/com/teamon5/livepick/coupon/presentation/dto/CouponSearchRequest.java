package com.teamon5.livepick.coupon.presentation.dto;

import com.msa.common.core.page.PageConstants;
import com.teamon5.livepick.coupon.application.dto.CouponSearchCondition;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record CouponSearchRequest(
    @Size(max = 100, message = "couponIds는 최대 100개까지 조회할 수 있습니다.")
    List<@NotNull(message = "couponIds에 빈 값이 있습니다.") UUID> couponIds,
    DiscountType discountType,
    @Size(max = 100, message = "keyword는 100자 이하여야 합니다.")
    String keyword,
    @Min(value = 0, message = "page는 0 이상이어야 합니다.")
    Integer page,
    @Min(value = 1, message = "size는 1 이상이어야 합니다.")
    @Max(value = PageConstants.MAX_SIZE, message = "size는 100 이하여야 합니다.")
    Integer size) {

  public CouponSearchCondition toCondition() {
    return new CouponSearchCondition(couponIds, discountType, keyword,
        page == null ? PageConstants.DEFAULT_PAGE : page,
        size == null ? PageConstants.DEFAULT_SIZE : size);
  }
}
