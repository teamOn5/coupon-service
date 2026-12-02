package com.teamon5.livepick.coupon.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import java.math.BigDecimal;

record Discount(DiscountType type, BigDecimal amount, BigDecimal rate, BigDecimal maxAmount) {

  private static final BigDecimal MAX_RATE = BigDecimal.valueOf(100);

  Discount {
    if (!isValid(type, amount, rate, maxAmount)) {
      throw new BusinessException(CouponErrorCode.INVALID_COUPON_DISCOUNT);
    }
  }

  private static boolean isValid(DiscountType type, BigDecimal amount, BigDecimal rate,
      BigDecimal maxAmount) {
    if (type == null) {
      return false;
    }
    return switch (type) {
      case FIXED -> isPositive(amount) && rate == null && maxAmount == null;
      case PERCENT -> amount == null && isValidRate(rate)
          && (maxAmount == null || isPositive(maxAmount));
    };
  }

  private static boolean isValidRate(BigDecimal rate) {
    return isPositive(rate) && rate.compareTo(MAX_RATE) <= 0;
  }

  private static boolean isPositive(BigDecimal value) {
    return value != null && value.signum() > 0;
  }
}
