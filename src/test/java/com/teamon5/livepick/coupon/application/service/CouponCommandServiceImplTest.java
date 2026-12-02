package com.teamon5.livepick.coupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

class CouponCommandServiceImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 2, 10, 0);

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

  private static Stream<Arguments> mismatchedDiscounts() {
    return Stream.of(
        Arguments.of(new BigDecimal("10"), null),
        Arguments.of(null, new BigDecimal("5000")));
  }
}
