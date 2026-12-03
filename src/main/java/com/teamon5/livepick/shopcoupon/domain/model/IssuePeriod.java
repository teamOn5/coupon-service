package com.teamon5.livepick.shopcoupon.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import java.time.LocalDateTime;

record IssuePeriod(LocalDateTime startAt, LocalDateTime endAt) {

  IssuePeriod {
    if (startAt == null || endAt == null || !startAt.isBefore(endAt)) {
      throw new BusinessException(ShopCouponErrorCode.INVALID_ISSUE_PERIOD);
    }
  }
}
