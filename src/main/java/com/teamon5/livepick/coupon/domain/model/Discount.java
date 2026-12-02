package com.teamon5.livepick.coupon.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import java.math.BigDecimal;

record Discount(DiscountType type, BigDecimal amount, BigDecimal rate, BigDecimal maxAmount) {

  private static final BigDecimal MAX_RATE = BigDecimal.valueOf(100);
  private static final int MAX_SCALE = 2;
  private static final int MAX_AMOUNT_INTEGER_DIGITS = 10;

  Discount {
    if (!isValid(type, amount, rate, maxAmount)) {
      throw new BusinessException(CouponErrorCode.INVALID_COUPON_DISCOUNT);
    }
  }

  // 금액 컬럼이 DECIMAL(12,2)라 범위를 넘는 값은 반올림되거나 저장에 실패해 복원할 수 없게 된다.
  static boolean isStorableAmount(BigDecimal value) {
    BigDecimal stripped = value.stripTrailingZeros();
    return stripped.scale() <= MAX_SCALE
        && stripped.precision() - stripped.scale() <= MAX_AMOUNT_INTEGER_DIGITS;
  }

  private static boolean isValid(DiscountType type, BigDecimal amount, BigDecimal rate,
      BigDecimal maxAmount) {
    if (type == null) {
      return false;
    }
    return switch (type) {
      case FIXED -> isPositiveAmount(amount) && rate == null && maxAmount == null;
      case PERCENT -> amount == null && isValidRate(rate)
          && (maxAmount == null || isPositiveAmount(maxAmount));
    };
  }

  private static boolean isValidRate(BigDecimal rate) {
    return isPositive(rate) && rate.compareTo(MAX_RATE) <= 0
        && rate.stripTrailingZeros().scale() <= MAX_SCALE;
  }

  private static boolean isPositiveAmount(BigDecimal value) {
    return isPositive(value) && isStorableAmount(value);
  }

  private static boolean isPositive(BigDecimal value) {
    return value != null && value.signum() > 0;
  }
}
