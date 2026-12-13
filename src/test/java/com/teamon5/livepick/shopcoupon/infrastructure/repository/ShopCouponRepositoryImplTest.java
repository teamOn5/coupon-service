package com.teamon5.livepick.shopcoupon.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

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

  @Test
  @SuppressWarnings("unchecked")
  void 쇼핑몰_쿠폰_목록을_최신순_페이지로_조회해_도메인_모델로_반환한다() {
    UUID shopCouponUuid = UUID.randomUUID();
    given(shopCouponJpaRepository.findAll(any(Specification.class), any(Pageable.class)))
        .willReturn(new PageImpl<>(List.of(entity(1L, shopCouponUuid)), PageRequest.of(1, 10),
            11));

    PageResult<ShopCoupon> result = repository.searchByShop(SHOP_ID, CouponType.GENERAL,
        ShopCouponStatus.ISSUING, 1, 10);

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(shopCouponJpaRepository).findAll(any(Specification.class), captor.capture());
    assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
    assertThat(captor.getValue().getPageSize()).isEqualTo(10);
    assertThat(captor.getValue().getSort())
        .isEqualTo(Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
    assertThat(result.content()).extracting(ShopCoupon::getShopCouponUuid)
        .containsExactly(shopCouponUuid);
    assertThat(result.page()).isEqualTo(1);
    assertThat(result.size()).isEqualTo(10);
    assertThat(result.totalElements()).isEqualTo(11);
  }

  @Test
  void 쇼핑몰의_활성_발행을_타입과_상태로_최신순_조회해_도메인_모델로_반환한다() {
    UUID shopCouponUuid = UUID.randomUUID();
    Sort latestFirst = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
    given(shopCouponJpaRepository
        .findAllByShopIdAndCouponTypeAndStatusAndActiveTrueAndDeletedAtIsNull(SHOP_ID,
            CouponType.GENERAL, ShopCouponStatus.ISSUING, latestFirst))
        .willReturn(List.of(entity(1L, shopCouponUuid)));

    List<ShopCoupon> result = repository.findActiveByShop(SHOP_ID, CouponType.GENERAL,
        ShopCouponStatus.ISSUING);

    assertThat(result).extracting(ShopCoupon::getShopCouponUuid).containsExactly(shopCouponUuid);
  }

  private ShopCouponEntity entity(Long id, UUID shopCouponUuid) {
    return new ShopCouponEntity(id, shopCouponUuid, 1L, SHOP_ID, CouponType.GENERAL, null, 100,
        0, 1, NOW, NOW.plusDays(1), true, ShopCouponStatus.ISSUING, NOW, NOW, null);
  }
}
