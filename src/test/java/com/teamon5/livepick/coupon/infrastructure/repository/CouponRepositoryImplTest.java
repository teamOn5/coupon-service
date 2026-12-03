package com.teamon5.livepick.coupon.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class CouponRepositoryImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final CouponJpaRepository couponJpaRepository = mock(CouponJpaRepository.class);
  private final CouponRepository repository = new CouponRepositoryImpl(couponJpaRepository);

  @Test
  void 도메인_모델을_엔티티로_바꿔_저장하고_저장된_모델을_반환한다() {
    Coupon coupon = Coupon.create("정액 쿠폰", null, DiscountType.FIXED, new BigDecimal("3000"),
        null, null, BigDecimal.ZERO);
    given(couponJpaRepository.save(any(CouponEntity.class))).willReturn(new CouponEntity(1L,
        coupon.getCouponUuid(), "정액 쿠폰", null, DiscountType.FIXED, new BigDecimal("3000.00"),
        null, null, new BigDecimal("0.00"), NOW, NOW));

    Coupon saved = repository.save(coupon);

    ArgumentCaptor<CouponEntity> captor = ArgumentCaptor.forClass(CouponEntity.class);
    verify(couponJpaRepository).save(captor.capture());
    assertThat(captor.getValue().getCouponUuid()).isEqualTo(coupon.getCouponUuid());
    assertThat(saved.getId()).isEqualTo(1L);
    assertThat(saved.getCouponUuid()).isEqualTo(coupon.getCouponUuid());
    assertThat(saved.getCreatedAt()).isEqualTo(NOW);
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

  @Test
  void 검색하면_최신순_페이지로_조회해_도메인_모델_페이지로_반환한다() {
    CouponEntity entity = new CouponEntity(1L, UUID.randomUUID(), "정액 쿠폰", null,
        DiscountType.FIXED, new BigDecimal("3000.00"), null, null, BigDecimal.ZERO, NOW, NOW);
    ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
    given(couponJpaRepository.findAll(ArgumentMatchers.<Specification<CouponEntity>>any(),
        pageableCaptor.capture()))
        .willReturn(new PageImpl<>(List.of(entity), PageRequest.of(2, 5), 11));

    PageResult<Coupon> result = repository.search(null, DiscountType.FIXED, "정액", 2, 5);

    Pageable pageable = pageableCaptor.getValue();
    assertThat(pageable.getPageNumber()).isEqualTo(2);
    assertThat(pageable.getPageSize()).isEqualTo(5);
    assertThat(pageable.getSort())
        .containsExactly(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
    assertThat(result.content()).extracting(Coupon::getCouponUuid)
        .containsExactly(entity.getCouponUuid());
    assertThat(result.totalElements()).isEqualTo(11);
    assertThat(result.totalPages()).isEqualTo(3);
  }

  @Test
  void 정보_수정으로_바뀐_행이_있으면_true_없으면_false를_반환한다() {
    UUID found = UUID.randomUUID();
    UUID missing = UUID.randomUUID();
    given(couponJpaRepository.updateDetails(eq(found), eq("새 이름"), isNull(), isNull(), any()))
        .willReturn(1);
    given(couponJpaRepository.updateDetails(eq(missing), eq("새 이름"), isNull(), isNull(),
        any())).willReturn(0);

    assertThat(repository.updateDetails(found, "새 이름", null, null)).isTrue();
    assertThat(repository.updateDetails(missing, "새 이름", null, null)).isFalse();
  }

  @Test
  void 할인_수정으로_바뀐_행이_있으면_true_없으면_false를_반환한다() {
    UUID found = UUID.randomUUID();
    UUID missing = UUID.randomUUID();
    BigDecimal amount = new BigDecimal("5000");
    given(couponJpaRepository.updateDiscount(eq(found), eq(DiscountType.FIXED), eq(amount),
        isNull(), isNull(), any())).willReturn(1);
    given(couponJpaRepository.updateDiscount(eq(missing), eq(DiscountType.FIXED), eq(amount),
        isNull(), isNull(), any())).willReturn(0);

    assertThat(repository.updateDiscount(found, DiscountType.FIXED, amount, null, null)).isTrue();
    assertThat(repository.updateDiscount(missing, DiscountType.FIXED, amount, null, null))
        .isFalse();
  }
}
