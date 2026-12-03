package com.teamon5.livepick.couponissue.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import java.math.BigDecimal;
import java.math.RoundingMode;

// 발급 뒤 쿠폰 정책의 할인 조건이 바뀌어도 이미 발급된 쿠폰의 할인액이 바뀌지 않도록 발급 시점 값을 복사해 둔다.
public record CouponSnapshot(String name, String description, DiscountType discountType,
    BigDecimal discountAmount, BigDecimal discountRate, BigDecimal maxDiscountAmount,
    BigDecimal minimumOrderAmount) {

  private static final int MAX_NAME_LENGTH = 100;
  private static final int MAX_DESCRIPTION_LENGTH = 500;
  private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
  private static final BigDecimal MAX_RATE = HUNDRED;
  private static final int MAX_SCALE = 2;
  private static final int MAX_AMOUNT_INTEGER_DIGITS = 10;

  public CouponSnapshot {
    if (!isValidName(name) || !isValidDescription(description)
        || !isValidDiscount(discountType, discountAmount, discountRate, maxDiscountAmount)
        || !isValidMinimumOrderAmount(minimumOrderAmount)) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_COUPON_SNAPSHOT);
    }
  }

  public boolean isApplicableTo(BigDecimal orderAmount) {
    return orderAmount.compareTo(minimumOrderAmount) >= 0;
  }

  // 할인액은 1원 미만을 버리고, 주문 금액을 넘지 않는다.
  public BigDecimal discountFor(BigDecimal orderAmount) {
    if (!isApplicableTo(orderAmount)) {
      return BigDecimal.ZERO;
    }
    BigDecimal discount = switch (discountType) {
      case FIXED -> discountAmount;
      case PERCENT -> percentDiscountFor(orderAmount);
    };
    return discount.min(orderAmount).setScale(0, RoundingMode.DOWN);
  }

  private BigDecimal percentDiscountFor(BigDecimal orderAmount) {
    BigDecimal discount = orderAmount.multiply(discountRate)
        .divide(HUNDRED, 0, RoundingMode.DOWN);
    return maxDiscountAmount == null ? discount : discount.min(maxDiscountAmount);
  }

  private static boolean isValidName(String name) {
    return name != null && !name.isBlank() && name.length() <= MAX_NAME_LENGTH;
  }

  private static boolean isValidDescription(String description) {
    return description == null || description.length() <= MAX_DESCRIPTION_LENGTH;
  }

  private static boolean isValidDiscount(DiscountType type, BigDecimal amount, BigDecimal rate,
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

  private static boolean isValidMinimumOrderAmount(BigDecimal amount) {
    return amount != null && amount.signum() >= 0 && isStorableAmount(amount);
  }

  private static boolean isValidRate(BigDecimal rate) {
    return rate != null && rate.signum() > 0 && rate.compareTo(MAX_RATE) <= 0
        && rate.stripTrailingZeros().scale() <= MAX_SCALE;
  }

  private static boolean isPositiveAmount(BigDecimal amount) {
    return amount != null && amount.signum() > 0 && isStorableAmount(amount);
  }

  // 금액 컬럼이 DECIMAL(12,2)라 범위를 넘는 값은 반올림되거나 저장에 실패해 복원할 수 없게 된다.
  private static boolean isStorableAmount(BigDecimal amount) {
    BigDecimal stripped = amount.stripTrailingZeros();
    return stripped.scale() <= MAX_SCALE
        && stripped.precision() - stripped.scale() <= MAX_AMOUNT_INTEGER_DIGITS;
  }
}
