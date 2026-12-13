package com.teamon5.livepick.coupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

class CouponCommandServiceImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 2, 10, 0);
  private static final UUID COUPON_UUID = UUID.randomUUID();
  private static final BigDecimal RATE = new BigDecimal("20");

  private final CouponRepository couponRepository = mock(CouponRepository.class);
  private final CouponCommandService couponCommandService =
      new CouponCommandServiceImpl(couponRepository);

  @Test
  void 쿠폰을_생성하면_저장된_쿠폰_정보를_반환한다() {
    CouponCreateCommand command = new CouponCreateCommand("겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20"), new BigDecimal("5000"),
        new BigDecimal("30000"));
    given(couponRepository.save(any(Coupon.class))).willAnswer(invocation -> {
      Coupon coupon = invocation.getArgument(0);
      return Coupon.restore(1L, coupon.getCouponUuid(), coupon.getName(),
          coupon.getDescription(), coupon.getDiscountType(), coupon.getDiscountAmount(),
          coupon.getDiscountRate(), coupon.getMaxDiscountAmount(),
          coupon.getMinimumOrderAmount(), NOW, NOW);
    });

    CouponResult result = couponCommandService.createCoupon(command);

    ArgumentCaptor<Coupon> captor = ArgumentCaptor.forClass(Coupon.class);
    verify(couponRepository).save(captor.capture());
    Coupon saved = captor.getValue();
    assertThat(saved.getName()).isEqualTo("겨울 니트 20% 할인");
    assertThat(saved.getDiscountType()).isEqualTo(DiscountType.PERCENT);
    assertThat(saved.getDiscountRate()).isEqualByComparingTo("20");
    assertThat(saved.getMaxDiscountAmount()).isEqualByComparingTo("5000");
    assertThat(saved.getMinimumOrderAmount()).isEqualByComparingTo("30000");
    assertThat(result.couponUuid()).isEqualTo(saved.getCouponUuid());
    assertThat(result.createdAt()).isEqualTo(NOW);
    assertThat(result.updatedAt()).isEqualTo(NOW);
  }

  @ParameterizedTest
  @MethodSource("mismatchedDiscounts")
  void 할인_방식과_맞지_않는_할인_정보면_저장하지_않고_예외(BigDecimal discountRate,
      BigDecimal maxDiscountAmount) {
    CouponCreateCommand command = new CouponCreateCommand("정액 쿠폰", null, DiscountType.FIXED,
        new BigDecimal("3000"), discountRate, maxDiscountAmount, BigDecimal.ZERO);

    assertThatThrownBy(() -> couponCommandService.createCoupon(command))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CouponErrorCode.INVALID_COUPON_DISCOUNT);
    verify(couponRepository, never()).save(any(Coupon.class));
  }

  @Test
  void 이름만_보내면_이름만_수정하고_할인_조건은_수정하지_않는다() {
    given(couponRepository.updateDetails(COUPON_UUID, "새 이름", null, null)).willReturn(true);
    given(couponRepository.findByCouponUuid(COUPON_UUID)).willReturn(Optional.of(fixedCoupon()));

    CouponResult result = couponCommandService.updateCoupon(detailsCommand("새 이름"));

    verify(couponRepository).updateDetails(COUPON_UUID, "새 이름", null, null);
    verify(couponRepository, never()).updateDiscount(any(), any(), any(), any(), any());
    assertThat(result.couponUuid()).isEqualTo(COUPON_UUID);
  }

  @Test
  void 할인_조건만_보내면_할인_묶음만_수정한다() {
    given(couponRepository.updateDiscount(COUPON_UUID, DiscountType.PERCENT, null, RATE, null))
        .willReturn(true);
    given(couponRepository.findByCouponUuid(COUPON_UUID)).willReturn(Optional.of(fixedCoupon()));

    couponCommandService.updateCoupon(new CouponUpdateCommand(COUPON_UUID, null, null,
        DiscountType.PERCENT, null, RATE, null, null));

    verify(couponRepository).updateDiscount(COUPON_UUID, DiscountType.PERCENT, null, RATE, null);
    verify(couponRepository, never()).updateDetails(any(), any(), any(), any());
  }

  @Test
  void 수정할_필드가_없으면_수정하지_않고_현재_쿠폰을_반환한다() {
    given(couponRepository.findByCouponUuid(COUPON_UUID)).willReturn(Optional.of(fixedCoupon()));

    CouponResult result = couponCommandService.updateCoupon(detailsCommand(null));

    verify(couponRepository, never()).updateDetails(any(), any(), any(), any());
    verify(couponRepository, never()).updateDiscount(any(), any(), any(), any(), any());
    assertThat(result.name()).isEqualTo("기존 이름");
  }

  @Test
  void 수정할_쿠폰이_없으면_COUPON_NOT_FOUND_예외() {
    given(couponRepository.updateDetails(COUPON_UUID, "새 이름", null, null)).willReturn(false);

    assertUpdateErrorCode(detailsCommand("새 이름"), CouponErrorCode.COUPON_NOT_FOUND);
  }

  @Test
  void 수정할_필드가_없어도_쿠폰이_없으면_COUPON_NOT_FOUND_예외() {
    given(couponRepository.findByCouponUuid(COUPON_UUID)).willReturn(Optional.empty());

    assertUpdateErrorCode(detailsCommand(null), CouponErrorCode.COUPON_NOT_FOUND);
  }

  @Test
  void 쿠폰명이_공백이면_수정하지_않고_INVALID_COUPON_NAME_예외() {
    assertUpdateErrorCode(detailsCommand(" "), CouponErrorCode.INVALID_COUPON_NAME);
    verifyNoInteractions(couponRepository);
  }

  @Test
  void 할인_유형_없이_할인율만_보내면_수정하지_않고_INVALID_COUPON_DISCOUNT_예외() {
    assertUpdateErrorCode(new CouponUpdateCommand(COUPON_UUID, "새 이름", null, null, null, RATE,
        null, null), CouponErrorCode.INVALID_COUPON_DISCOUNT);
    verifyNoInteractions(couponRepository);
  }

  private static Stream<Arguments> mismatchedDiscounts() {
    return Stream.of(
        Arguments.of(new BigDecimal("10"), null),
        Arguments.of(null, new BigDecimal("5000")));
  }

  private CouponUpdateCommand detailsCommand(String name) {
    return new CouponUpdateCommand(COUPON_UUID, name, null, null, null, null, null, null);
  }

  private Coupon fixedCoupon() {
    return Coupon.restore(1L, COUPON_UUID, "기존 이름", "기존 설명", DiscountType.FIXED,
        new BigDecimal("3000.00"), null, null, BigDecimal.ZERO, NOW, NOW);
  }

  private void assertUpdateErrorCode(CouponUpdateCommand command, CouponErrorCode errorCode) {
    assertThatThrownBy(() -> couponCommandService.updateCoupon(command))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(errorCode);
  }
}
