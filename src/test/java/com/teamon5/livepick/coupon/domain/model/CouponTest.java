package com.teamon5.livepick.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CouponTest {

  private static final String NAME = "신규 가입 쿠폰";
  private static final BigDecimal AMOUNT = new BigDecimal("3000");
  private static final BigDecimal RATE = new BigDecimal("10");
  private static final BigDecimal MAX_AMOUNT = new BigDecimal("5000");

  @Test
  void 정액_쿠폰을_생성하면_할인_금액만_기록되고_외부_식별자가_발급된다() {
    Coupon coupon = Coupon.create(NAME, "설명", DiscountType.FIXED, AMOUNT, null, null,
        BigDecimal.ZERO);

    assertThat(coupon.getId()).isNull();
    assertThat(coupon.getCouponUuid()).isNotNull();
    assertThat(coupon.getName()).isEqualTo(NAME);
    assertThat(coupon.getDiscountType()).isEqualTo(DiscountType.FIXED);
    assertThat(coupon.getDiscountAmount()).isEqualTo(AMOUNT);
    assertThat(coupon.getDiscountRate()).isNull();
    assertThat(coupon.getMaxDiscountAmount()).isNull();
    assertThat(coupon.getMinimumOrderAmount()).isEqualTo(BigDecimal.ZERO);
  }

  @ParameterizedTest
  @MethodSource("validPercentDiscounts")
  void 정률_쿠폰은_할인율_100_이하와_선택적인_최대_할인_금액으로_생성할_수_있다(BigDecimal rate,
      BigDecimal maxAmount) {
    Coupon coupon = Coupon.create(NAME, null, DiscountType.PERCENT, null, rate, maxAmount,
        BigDecimal.ZERO);

    assertThat(coupon.getDiscountAmount()).isNull();
    assertThat(coupon.getDiscountRate()).isEqualTo(rate);
    assertThat(coupon.getMaxDiscountAmount()).isEqualTo(maxAmount);
  }

  @ParameterizedTest
  @MethodSource("invalidNameAndDescriptions")
  void 쿠폰명이나_설명이_길이_규칙을_어기면_예외가_발생한다(String name, String description,
      CouponErrorCode errorCode) {
    assertErrorCode(() -> Coupon.create(name, description, DiscountType.FIXED, AMOUNT, null,
        null, BigDecimal.ZERO), errorCode);
  }

  @ParameterizedTest
  @MethodSource("invalidDiscounts")
  void 할인_정보가_할인_방식과_맞지_않으면_예외가_발생한다(DiscountType type, BigDecimal amount,
      BigDecimal rate, BigDecimal maxAmount) {
    assertErrorCode(() -> Coupon.create(NAME, null, type, amount, rate, maxAmount,
        BigDecimal.ZERO), CouponErrorCode.INVALID_COUPON_DISCOUNT);
  }

  @ParameterizedTest
  @MethodSource("invalidMinimumOrderAmounts")
  void 최소_주문_금액이_음수이거나_자릿수를_넘으면_예외가_발생한다(BigDecimal minimumOrderAmount) {
    assertErrorCode(() -> Coupon.create(NAME, null, DiscountType.FIXED, AMOUNT, null, null,
        minimumOrderAmount), CouponErrorCode.INVALID_MINIMUM_ORDER_AMOUNT);
  }

  @Test
  void 최소_주문_금액_없이_생성하면_0으로_설정된다() {
    Coupon coupon = Coupon.create(NAME, null, DiscountType.FIXED, AMOUNT, null, null, null);

    assertThat(coupon.getMinimumOrderAmount()).isEqualByComparingTo(BigDecimal.ZERO);
  }

  @Test
  void 최소_주문_금액_없이_복원하면_예외가_발생한다() {
    assertErrorCode(() -> Coupon.restore(1L, UUID.randomUUID(), NAME, null, DiscountType.FIXED,
        AMOUNT, null, null, null, null, null), CouponErrorCode.INVALID_MINIMUM_ORDER_AMOUNT);
  }

  @Test
  void 복원하면_id와_외부_식별자와_일시가_유지된다() {
    UUID couponUuid = UUID.randomUUID();
    LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 9, 0);
    LocalDateTime updatedAt = createdAt.plusHours(1);

    Coupon coupon = Coupon.restore(1L, couponUuid, NAME, null, DiscountType.FIXED, AMOUNT, null,
        null, BigDecimal.ZERO, createdAt, updatedAt);

    assertThat(coupon.getId()).isEqualTo(1L);
    assertThat(coupon.getCouponUuid()).isEqualTo(couponUuid);
    assertThat(coupon.getCreatedAt()).isEqualTo(createdAt);
    assertThat(coupon.getUpdatedAt()).isEqualTo(updatedAt);
  }

  @Test
  void 컬럼_자릿수에_맞는_경계값은_생성할_수_있다() {
    BigDecimal maxColumnAmount = new BigDecimal("9999999999.99");

    Coupon fixed = Coupon.create(NAME, null, DiscountType.FIXED, new BigDecimal("0.01"), null,
        null, maxColumnAmount);
    Coupon percent = Coupon.create(NAME, null, DiscountType.PERCENT, null,
        new BigDecimal("0.01"), new BigDecimal("1.500"), BigDecimal.ZERO);

    assertThat(fixed.getDiscountAmount()).isEqualTo(new BigDecimal("0.01"));
    assertThat(fixed.getMinimumOrderAmount()).isEqualTo(maxColumnAmount);
    assertThat(percent.getDiscountRate()).isEqualTo(new BigDecimal("0.01"));
  }

  @Test
  void 수정할_이름_설명_최소_주문_금액이_null이면_검사를_통과한다() {
    Coupon.validateDetailsUpdate(null, null, null);
  }

  @ParameterizedTest
  @MethodSource("invalidDetailsUpdates")
  void 수정할_이름_설명_최소_주문_금액이_규칙을_어기면_예외(String name, String description,
      BigDecimal minimumOrderAmount, CouponErrorCode errorCode) {
    assertErrorCode(() -> Coupon.validateDetailsUpdate(name, description, minimumOrderAmount),
        errorCode);
  }

  @Test
  void 수정할_할인_조건이_유형에_맞으면_검사를_통과한다() {
    Coupon.validateDiscountUpdate(DiscountType.PERCENT, null, RATE, MAX_AMOUNT);
  }

  @Test
  void 수정할_할인_조건에_유형이_없으면_INVALID_COUPON_DISCOUNT_예외() {
    assertErrorCode(() -> Coupon.validateDiscountUpdate(null, null, RATE, null),
        CouponErrorCode.INVALID_COUPON_DISCOUNT);
  }

  private static Stream<Arguments> invalidDetailsUpdates() {
    return Stream.of(
        Arguments.of(" ", null, null, CouponErrorCode.INVALID_COUPON_NAME),
        Arguments.of("가".repeat(101), null, null, CouponErrorCode.INVALID_COUPON_NAME),
        Arguments.of(null, "가".repeat(501), null, CouponErrorCode.INVALID_COUPON_DESCRIPTION),
        Arguments.of(null, null, new BigDecimal("-1"),
            CouponErrorCode.INVALID_MINIMUM_ORDER_AMOUNT));
  }

  private static Stream<Arguments> validPercentDiscounts() {
    return Stream.of(
        Arguments.of(RATE, null),
        Arguments.of(new BigDecimal("100"), MAX_AMOUNT));
  }

  private static Stream<Arguments> invalidNameAndDescriptions() {
    return Stream.of(
        Arguments.of(null, null, CouponErrorCode.INVALID_COUPON_NAME),
        Arguments.of(" ", null, CouponErrorCode.INVALID_COUPON_NAME),
        Arguments.of("가".repeat(101), null, CouponErrorCode.INVALID_COUPON_NAME),
        Arguments.of(NAME, "가".repeat(501), CouponErrorCode.INVALID_COUPON_DESCRIPTION));
  }

  private static Stream<Arguments> invalidDiscounts() {
    return Stream.of(
        Arguments.of(null, AMOUNT, null, null),
        Arguments.of(DiscountType.FIXED, BigDecimal.ZERO, null, null),
        Arguments.of(DiscountType.FIXED, AMOUNT, RATE, null),
        Arguments.of(DiscountType.FIXED, AMOUNT, null, MAX_AMOUNT),
        Arguments.of(DiscountType.PERCENT, null, BigDecimal.ZERO, null),
        Arguments.of(DiscountType.PERCENT, null, new BigDecimal("100.01"), null),
        Arguments.of(DiscountType.PERCENT, AMOUNT, RATE, null),
        Arguments.of(DiscountType.PERCENT, null, RATE, BigDecimal.ZERO),
        Arguments.of(DiscountType.FIXED, new BigDecimal("0.001"), null, null),
        Arguments.of(DiscountType.FIXED, new BigDecimal("10000000000"), null, null),
        Arguments.of(DiscountType.PERCENT, null, new BigDecimal("0.001"), null),
        Arguments.of(DiscountType.PERCENT, null, RATE, new BigDecimal("0.001")),
        Arguments.of(DiscountType.PERCENT, null, RATE, new BigDecimal("10000000000")));
  }

  private static Stream<Arguments> invalidMinimumOrderAmounts() {
    return Stream.of(Arguments.of(new BigDecimal("-1")), Arguments.of(new BigDecimal("0.001")),
        Arguments.of(new BigDecimal("10000000000")));
  }

  private void assertErrorCode(Runnable action, CouponErrorCode errorCode) {
    assertThatThrownBy(action::run)
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(errorCode);
  }
}
