package com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository;

import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopCouponJpaRepository extends JpaRepository<ShopCouponEntity, Long> {

  Optional<ShopCouponEntity> findByShopCouponUuid(UUID shopCouponUuid);
}
