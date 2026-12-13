package com.teamon5.livepick.coupon.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class Coupon {

  private static final int MAX_NAME_LENGTH = 100;
  private static final int MAX_DESCRIPTION_LENGTH = 500;

  private Long id;
  private final UUID couponUuid;
  private final String name;
  private final String description;

  @Getter(AccessLevel.NONE)
  private final Discount discount;
  private final BigDecimal minimumOrderAmount;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  private Coupon(UUID couponUuid, String name, String description, Discount discount,
      BigDecimal minimumOrderAmount) {
    validateName(name);
    validateDescription(description);
    validateMinimumOrderAmount(minimumOrderAmount);
    this.couponUuid = Objects.requireNonNull(couponUuid);
    this.name = name;
    this.description = description;
    this.discount = Objects.requireNonNull(discount);
    this.minimumOrderAmount = minimumOrderAmount;
  }

  public static Coupon create(String name, String description, DiscountType discountType,
      BigDecimal discountAmount, BigDecimal discountRate, BigDecimal maxDiscountAmount,
      BigDecimal minimumOrderAmount) {
    return new Coupon(UUID.randomUUID(), name, description,
        new Discount(discountType, discountAmount, discountRate, maxDiscountAmount),
        minimumOrderAmount == null ? BigDecimal.ZERO : minimumOrderAmount);
  }

  public static Coupon restore(Long id, UUID couponUuid, String name, String description,
      DiscountType discountType, BigDecimal discountAmount, BigDecimal discountRate,
      BigDecimal maxDiscountAmount, BigDecimal minimumOrderAmount, LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    Coupon coupon = new Coupon(couponUuid, name, description,
        new Discount(discountType, discountAmount, discountRate, maxDiscountAmount),
        minimumOrderAmount);
    coupon.id = id;
    coupon.createdAt = createdAt;
    coupon.updatedAt = updatedAt;
    return coupon;
  }

  public DiscountType getDiscountType() {
    return discount.type();
  }

  public BigDecimal getDiscountAmount() {
    return discount.amount();
  }

  public BigDecimal getDiscountRate() {
    return discount.rate();
  }

  public BigDecimal getMaxDiscountAmount() {
    return discount.maxAmount();
  }

  public static void validateDetailsUpdate(String name, String description,
      BigDecimal minimumOrderAmount) {
    if (name != null) {
      validateName(name);
    }
    validateDescription(description);
    if (minimumOrderAmount != null) {
      validateMinimumOrderAmount(minimumOrderAmount);
    }
  }

  public static void validateDiscountUpdate(DiscountType discountType, BigDecimal discountAmount,
      BigDecimal discountRate, BigDecimal maxDiscountAmount) {
    new Discount(discountType, discountAmount, discountRate, maxDiscountAmount);
  }

  private static void validateName(String name) {
    if (name == null || name.isBlank() || name.length() > MAX_NAME_LENGTH) {
      throw new BusinessException(CouponErrorCode.INVALID_COUPON_NAME);
    }
  }

  private static void validateDescription(String description) {
    if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
      throw new BusinessException(CouponErrorCode.INVALID_COUPON_DESCRIPTION);
    }
  }

  private static void validateMinimumOrderAmount(BigDecimal minimumOrderAmount) {
    if (minimumOrderAmount == null || minimumOrderAmount.signum() < 0
        || !Discount.isStorableAmount(minimumOrderAmount)) {
      throw new BusinessException(CouponErrorCode.INVALID_MINIMUM_ORDER_AMOUNT);
    }
  }
}
