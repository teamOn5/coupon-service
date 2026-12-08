package com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ShopCouponJpaRepository extends JpaRepository<ShopCouponEntity, Long>,
    JpaSpecificationExecutor<ShopCouponEntity> {

  Optional<ShopCouponEntity> findByShopCouponUuid(UUID shopCouponUuid);

  List<ShopCouponEntity> findAllByShopIdAndCouponTypeAndStatusAndActiveTrueAndDeletedAtIsNull(
      UUID shopId, CouponType couponType, ShopCouponStatus status, Sort sort);

  boolean existsByShopIdAndCouponId(UUID shopId, Long couponId);
}
