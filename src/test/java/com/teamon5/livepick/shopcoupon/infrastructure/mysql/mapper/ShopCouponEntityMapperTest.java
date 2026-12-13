package com.teamon5.livepick.shopcoupon.infrastructure.mysql.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ShopCouponEntityMapperTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 9, 0);

  @Test
  void 쇼핑몰_쿠폰을_엔티티로_변환하면_모든_필드가_옮겨진다() {
    UUID shopId = UUID.randomUUID();
    ShopCoupon shopCoupon = ShopCoupon.create(1L, shopId, CouponType.LIVE, 50, 100, 2, NOW,
        NOW.plusDays(1));

    ShopCouponEntity entity = ShopCouponEntityMapper.toEntity(shopCoupon);

    assertThat(entity.getId()).isNull();
    assertThat(entity.getShopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
    assertThat(entity.getCouponId()).isEqualTo(1L);
    assertThat(entity.getShopId()).isEqualTo(shopId);
    assertThat(entity.getCouponType()).isEqualTo(CouponType.LIVE);
    assertThat(entity.getUnlockViewerCount()).isEqualTo(50);
    assertThat(entity.getTotalQuantity()).isEqualTo(100);
    assertThat(entity.getIssuedQuantity()).isZero();
    assertThat(entity.getPerUserLimit()).isEqualTo(2);
    assertThat(entity.getStartAt()).isEqualTo(NOW);
    assertThat(entity.getEndAt()).isEqualTo(NOW.plusDays(1));
    assertThat(entity.isActive()).isTrue();
    assertThat(entity.getStatus()).isEqualTo(shopCoupon.getStatus());
    assertThat(entity.getCreatedAt()).isNull();
    assertThat(entity.getUpdatedAt()).isNull();
    assertThat(entity.getDeletedAt()).isNull();
  }

  @Test
  void 엔티티를_도메인으로_복원하면_id와_상태와_일시가_유지된다() {
    ShopCouponEntity entity = new ShopCouponEntity(5L, UUID.randomUUID(), 1L, UUID.randomUUID(),
        CouponType.GENERAL, null, null, 7, 1, NOW, NOW.plusDays(1), false,
        ShopCouponStatus.INACTIVE, NOW, NOW.plusHours(1), NOW.plusHours(2));

    ShopCoupon shopCoupon = ShopCouponEntityMapper.toDomain(entity);

    assertThat(shopCoupon.getId()).isEqualTo(5L);
    assertThat(shopCoupon.getShopCouponUuid()).isEqualTo(entity.getShopCouponUuid());
    assertThat(shopCoupon.getShopId()).isEqualTo(entity.getShopId());
    assertThat(shopCoupon.getTotalQuantity()).isNull();
    assertThat(shopCoupon.getIssuedQuantity()).isEqualTo(7);
    assertThat(shopCoupon.isActive()).isFalse();
    assertThat(shopCoupon.getStatus()).isEqualTo(ShopCouponStatus.INACTIVE);
    assertThat(shopCoupon.getCreatedAt()).isEqualTo(NOW);
    assertThat(shopCoupon.getUpdatedAt()).isEqualTo(NOW.plusHours(1));
    assertThat(shopCoupon.getDeletedAt()).isEqualTo(NOW.plusHours(2));
  }
}
