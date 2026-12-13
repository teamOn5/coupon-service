package com.teamon5.livepick.couponissue.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;
import com.teamon5.livepick.couponissue.infrastructure.mysql.repository.UserCouponJpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class UserCouponRepositoryImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);
  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final BigDecimal AMOUNT = new BigDecimal("3000");
  private static final CouponSnapshot SNAPSHOT = new CouponSnapshot("신규 가입 쿠폰", null,
      DiscountType.FIXED, AMOUNT, null, null, BigDecimal.ZERO);

  private final UserCouponJpaRepository userCouponJpaRepository =
      mock(UserCouponJpaRepository.class);
  private final UserCouponRepository repository =
      new UserCouponRepositoryImpl(userCouponJpaRepository);

  @Test
  void 도메인_모델을_엔티티로_바꿔_저장하고_저장된_모델을_반환한다() {
    UserCoupon userCoupon = UserCoupon.create(1L, USER_ID, SHOP_ID, SNAPSHOT, IssueSource.CLAIM,
        null, null, NOW, NOW.plusDays(7));
    given(userCouponJpaRepository.save(any(UserCouponEntity.class)))
        .willReturn(entity(1L, userCoupon.getUserCouponUuid()));

    UserCoupon saved = repository.save(userCoupon);

    ArgumentCaptor<UserCouponEntity> captor = ArgumentCaptor.forClass(UserCouponEntity.class);
    verify(userCouponJpaRepository).save(captor.capture());
    assertThat(captor.getValue().getUserCouponUuid()).isEqualTo(userCoupon.getUserCouponUuid());
    assertThat(saved.getId()).isEqualTo(1L);
    assertThat(saved.getUserCouponUuid()).isEqualTo(userCoupon.getUserCouponUuid());
    assertThat(saved.getUpdatedAt()).isEqualTo(NOW);
  }

  @Test
  void UUID로_조회한_엔티티를_도메인_모델로_바꿔_반환한다() {
    UUID userCouponUuid = UUID.randomUUID();
    given(userCouponJpaRepository.findByUserCouponUuid(userCouponUuid))
        .willReturn(Optional.of(entity(2L, userCouponUuid)));

    Optional<UserCoupon> found = repository.findByUserCouponUuid(userCouponUuid);

    assertThat(found).isPresent();
    assertThat(found.get().getId()).isEqualTo(2L);
    assertThat(found.get().getUserCouponUuid()).isEqualTo(userCouponUuid);
  }

  @Test
  void UUID로_조회한_엔티티가_없으면_빈_값을_반환한다() {
    UUID userCouponUuid = UUID.randomUUID();
    given(userCouponJpaRepository.findByUserCouponUuid(userCouponUuid))
        .willReturn(Optional.empty());

    assertThat(repository.findByUserCouponUuid(userCouponUuid)).isEmpty();
  }

  @Test
  void 사용자가_받은_발행_ID_목록을_반환한다() {
    given(userCouponJpaRepository.findShopCouponIdsByUserId(USER_ID, List.of(1L, 2L)))
        .willReturn(List.of(2L));

    assertThat(repository.findIssuedShopCouponIds(USER_ID, List.of(1L, 2L))).containsExactly(2L);
  }

  private UserCouponEntity entity(Long id, UUID userCouponUuid) {
    return new UserCouponEntity(id, userCouponUuid, 1L, USER_ID, SHOP_ID, "신규 가입 쿠폰", null,
        DiscountType.FIXED, AMOUNT, null, null, BigDecimal.ZERO, UserCouponStatus.ISSUED,
        IssueSource.CLAIM, null, null, null, NOW, NOW.plusDays(7), null, null, NOW);
  }
}
