package com.teamon5.livepick.coupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CouponQueryServiceImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final CouponRepository couponRepository = mock(CouponRepository.class);
  private final CouponQueryService couponQueryService =
      new CouponQueryServiceImpl(couponRepository);

  @Test
  void 쿠폰_UUID로_조회하면_쿠폰_정보를_반환한다() {
    UUID couponUuid = UUID.randomUUID();
    Coupon coupon = Coupon.restore(1L, couponUuid, "겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20.00"), new BigDecimal("5000.00"),
        new BigDecimal("30000.00"), NOW, NOW);
    given(couponRepository.findByCouponUuid(couponUuid)).willReturn(Optional.of(coupon));

    CouponResult result = couponQueryService.getCoupon(couponUuid);

    assertThat(result.couponUuid()).isEqualTo(couponUuid);
    assertThat(result.name()).isEqualTo("겨울 니트 20% 할인");
    assertThat(result.description()).isEqualTo("니트 전 상품");
    assertThat(result.discountType()).isEqualTo(DiscountType.PERCENT);
    assertThat(result.discountAmount()).isNull();
    assertThat(result.discountRate()).isEqualTo(new BigDecimal("20.00"));
    assertThat(result.maxDiscountAmount()).isEqualTo(new BigDecimal("5000.00"));
    assertThat(result.minimumOrderAmount()).isEqualTo(new BigDecimal("30000.00"));
    assertThat(result.createdAt()).isEqualTo(NOW);
    assertThat(result.updatedAt()).isEqualTo(NOW);
  }

  @Test
  void 쿠폰이_없으면_COUPON_NOT_FOUND_예외() {
    UUID couponUuid = UUID.randomUUID();
    given(couponRepository.findByCouponUuid(couponUuid)).willReturn(Optional.empty());

    assertThatThrownBy(() -> couponQueryService.getCoupon(couponUuid))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CouponErrorCode.COUPON_NOT_FOUND);
  }
}
