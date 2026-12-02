package com.teamon5.livepick.coupon.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CouponRepositoryImplTest {

  private final CouponJpaRepository couponJpaRepository = mock(CouponJpaRepository.class);
  private final CouponRepository repository = new CouponRepositoryImpl(couponJpaRepository);

  @Test
  void 도메인_모델을_엔티티로_바꿔_저장한다() {
    Coupon coupon = Coupon.create("정액 쿠폰", null, DiscountType.FIXED, new BigDecimal("3000"),
        null, null, BigDecimal.ZERO);

    repository.save(coupon);

    ArgumentCaptor<CouponEntity> captor = ArgumentCaptor.forClass(CouponEntity.class);
    verify(couponJpaRepository).save(captor.capture());
    assertThat(captor.getValue().getCouponUuid()).isEqualTo(coupon.getCouponUuid());
  }
}
