package com.teamon5.livepick.couponissue.presentation.dto;

import com.msa.common.core.page.PageConstants;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSearchCondition;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

public record UserCouponSearchRequest(
    UserCouponStatus status,
    UUID shopId,
    @PositiveOrZero(message = "orderAmount는 0 이상이어야 합니다.")
    @Digits(integer = 10, fraction = 2, message = "orderAmount 형식이 올바르지 않습니다.")
    BigDecimal orderAmount,
    @Min(value = 0, message = "page는 0 이상이어야 합니다.")
    Integer page,
    @Min(value = 1, message = "size는 1 이상이어야 합니다.")
    @Max(value = PageConstants.MAX_SIZE, message = "size는 100 이하여야 합니다.")
    Integer size) {

  // 주문 진행 중(RESERVED)인 쿠폰은 쿠폰함에 노출하지 않는다.
  @AssertTrue(message = "status는 ISSUED, USED, EXPIRED 중 하나여야 합니다.")
  public boolean isSearchableStatus() {
    return status != UserCouponStatus.RESERVED;
  }

  public UserCouponSearchCondition toCondition(UUID userId) {
    return new UserCouponSearchCondition(userId, shopId,
        status == null ? UserCouponStatus.ISSUED : status, orderAmount,
        page == null ? PageConstants.DEFAULT_PAGE : page,
        size == null ? PageConstants.DEFAULT_SIZE : size);
  }
}
