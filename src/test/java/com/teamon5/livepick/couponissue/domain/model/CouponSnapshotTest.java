package com.teamon5.livepick.couponissue.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class CouponSnapshotTest {

  private static final BigDecimal AMOUNT = new BigDecimal("3000");
  private static final BigDecimal RATE = new BigDecimal("10.5");

  @Test
  void 정액_할인_스냅샷을_만든다() {
    CouponSnapshot snapshot = new CouponSnapshot("신규 가입 쿠폰", null, DiscountType.FIXED, AMOUNT,
        null, null, BigDecimal.ZERO);

    assertThat(snapshot.discountType()).isEqualTo(DiscountType.FIXED);
    assertThat(snapshot.discountAmount()).isEqualByComparingTo(AMOUNT);
    assertThat(snapshot.minimumOrderAmount()).isZero();
  }

  @Test
  void 정률_할인_스냅샷은_최대_할인_금액_없이_만들_수_있다() {
    CouponSnapshot snapshot = new CouponSnapshot("라이브 쿠폰", "설명", DiscountType.PERCENT, null,
        RATE, null, new BigDecimal("10000"));

    assertThat(snapshot.discountRate()).isEqualByComparingTo(RATE);
    assertThat(snapshot.maxDiscountAmount()).isNull();
  }

  @ParameterizedTest
  @CsvSource({
      "29999, false",
      "30000, true"
  })
  void 주문_금액이_최소_주문_금액_이상이면_적용할_수_있다(BigDecimal orderAmount, boolean expected) {
    CouponSnapshot snapshot = new CouponSnapshot("쿠폰", null, DiscountType.FIXED, AMOUNT, null,
        null, new BigDecimal("30000"));

    assertThat(snapshot.isApplicableTo(orderAmount)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({
      "3000.50, 10000, 3000",
      "3000, 2000, 2000"
  })
  void 정액_할인액은_원_단위로_내리고_주문_금액을_넘지_않는다(BigDecimal amount,
      BigDecimal orderAmount, BigDecimal expected) {
    CouponSnapshot snapshot = new CouponSnapshot("쿠폰", null, DiscountType.FIXED, amount, null,
        null, BigDecimal.ZERO);

    assertThat(snapshot.discountFor(orderAmount)).isEqualByComparingTo(expected);
  }

  @ParameterizedTest
  @CsvSource({
      "20, 5000, 20000, 4000",
      "20, 5000, 30000, 5000",
      "10.5, , 9999, 1049",
      "100, , 7000, 7000"
  })
  void 정률_할인액은_원_단위로_내리고_최대_할인_금액을_넘지_않는다(BigDecimal rate,
      BigDecimal maxAmount, BigDecimal orderAmount, BigDecimal expected) {
    CouponSnapshot snapshot = new CouponSnapshot("쿠폰", null, DiscountType.PERCENT, null, rate,
        maxAmount, BigDecimal.ZERO);

    assertThat(snapshot.discountFor(orderAmount)).isEqualByComparingTo(expected);
  }

  @Test
  void 최소_주문_금액에_못_미치면_할인액은_0이다() {
    CouponSnapshot snapshot = new CouponSnapshot("쿠폰", null, DiscountType.PERCENT, null, RATE,
        null, new BigDecimal("30000"));

    assertThat(snapshot.discountFor(new BigDecimal("29999"))).isZero();
  }

  @ParameterizedTest
  @MethodSource("invalidSnapshots")
  void 스냅샷_값이_쿠폰_정책_규칙에_맞지_않으면_예외가_발생한다(String name, String description,
      DiscountType type, BigDecimal amount, BigDecimal rate, BigDecimal maxAmount,
      BigDecimal minimumOrderAmount) {
    assertThatThrownBy(() -> new CouponSnapshot(name, description, type, amount, rate, maxAmount,
        minimumOrderAmount))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(CouponIssueErrorCode.INVALID_COUPON_SNAPSHOT);
  }

  private static Stream<Arguments> invalidSnapshots() {
    BigDecimal zero = BigDecimal.ZERO;
    return Stream.of(
        Arguments.of(null, null, DiscountType.FIXED, AMOUNT, null, null, zero),
        Arguments.of(" ", null, DiscountType.FIXED, AMOUNT, null, null, zero),
        Arguments.of("a".repeat(101), null, DiscountType.FIXED, AMOUNT, null, null, zero),
        Arguments.of("쿠폰", "a".repeat(501), DiscountType.FIXED, AMOUNT, null, null, zero),
        Arguments.of("쿠폰", null, null, AMOUNT, null, null, zero),
        Arguments.of("쿠폰", null, DiscountType.FIXED, null, null, null, zero),
        Arguments.of("쿠폰", null, DiscountType.FIXED, AMOUNT, RATE, null, zero),
        Arguments.of("쿠폰", null, DiscountType.FIXED, new BigDecimal("0.001"), null, null, zero),
        Arguments.of("쿠폰", null, DiscountType.PERCENT, AMOUNT, RATE, null, zero),
        Arguments.of("쿠폰", null, DiscountType.PERCENT, null, new BigDecimal("100.01"), null,
            zero),
        Arguments.of("쿠폰", null, DiscountType.PERCENT, null, RATE, zero, zero),
        Arguments.of("쿠폰", null, DiscountType.FIXED, AMOUNT, null, null, null),
        Arguments.of("쿠폰", null, DiscountType.FIXED, AMOUNT, null, null, new BigDecimal("-1")),
        Arguments.of("쿠폰", null, DiscountType.FIXED, AMOUNT, null, null,
            new BigDecimal("12345678901")));
  }
}
