package com.teamon5.livepick.shopcoupon.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ShopCouponRepositoryImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);
  private static final UUID SHOP_ID = UUID.randomUUID();

  private final ShopCouponJpaRepository shopCouponJpaRepository =
      mock(ShopCouponJpaRepository.class);
  private final ShopCouponRepository repository =
      new ShopCouponRepositoryImpl(shopCouponJpaRepository);

  @Test
  void 도메인_모델을_엔티티로_바꿔_저장하고_저장된_모델을_반환한다() {
    ShopCoupon shopCoupon = ShopCoupon.create(1L, SHOP_ID, CouponType.GENERAL, null, 100, null,
        NOW, NOW.plusDays(1));
    given(shopCouponJpaRepository.save(any(ShopCouponEntity.class)))
        .willReturn(entity(1L, shopCoupon.getShopCouponUuid()));

    ShopCoupon saved = repository.save(shopCoupon);

    ArgumentCaptor<ShopCouponEntity> captor = ArgumentCaptor.forClass(ShopCouponEntity.class);
    verify(shopCouponJpaRepository).save(captor.capture());
    assertThat(captor.getValue().getShopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
    assertThat(saved.getId()).isEqualTo(1L);
    assertThat(saved.getShopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
    assertThat(saved.getCreatedAt()).isEqualTo(NOW);
  }

  @Test
  void UUID로_조회한_엔티티를_도메인_모델로_바꿔_반환한다() {
    UUID shopCouponUuid = UUID.randomUUID();
    given(shopCouponJpaRepository.findByShopCouponUuid(shopCouponUuid))
        .willReturn(Optional.of(entity(2L, shopCouponUuid)));

    Optional<ShopCoupon> found = repository.findByShopCouponUuid(shopCouponUuid);

    assertThat(found).isPresent();
    assertThat(found.get().getId()).isEqualTo(2L);
    assertThat(found.get().getShopCouponUuid()).isEqualTo(shopCouponUuid);
  }

  @Test
  void UUID로_조회한_엔티티가_없으면_빈_값을_반환한다() {
    UUID shopCouponUuid = UUID.randomUUID();
    given(shopCouponJpaRepository.findByShopCouponUuid(shopCouponUuid))
        .willReturn(Optional.empty());

    assertThat(repository.findByShopCouponUuid(shopCouponUuid)).isEmpty();
  }

  private ShopCouponEntity entity(Long id, UUID shopCouponUuid) {
    return new ShopCouponEntity(id, shopCouponUuid, 1L, SHOP_ID, CouponType.GENERAL, null, 100,
        0, 1, NOW, NOW.plusDays(1), true, NOW, NOW, null);
  }
}
