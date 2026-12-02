package com.teamon5.livepick.coupon.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CouponRepositoryImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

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

  @Test
  void UUID로_조회한_엔티티를_도메인_모델로_바꿔_반환한다() {
    UUID couponUuid = UUID.randomUUID();
    CouponEntity entity = new CouponEntity(1L, couponUuid, "정액 쿠폰", null, DiscountType.FIXED,
        new BigDecimal("3000.00"), null, null, BigDecimal.ZERO, NOW, NOW);
    given(couponJpaRepository.findByCouponUuid(couponUuid)).willReturn(Optional.of(entity));

    Optional<Coupon> found = repository.findByCouponUuid(couponUuid);

    assertThat(found).isPresent();
    assertThat(found.get().getId()).isEqualTo(1L);
    assertThat(found.get().getCouponUuid()).isEqualTo(couponUuid);
  }

  @Test
  void UUID로_조회한_엔티티가_없으면_빈_값을_반환한다() {
    UUID couponUuid = UUID.randomUUID();
    given(couponJpaRepository.findByCouponUuid(couponUuid)).willReturn(Optional.empty());

    assertThat(repository.findByCouponUuid(couponUuid)).isEmpty();
  }
}
