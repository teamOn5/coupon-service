package com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShopCouponJpaRepository extends JpaRepository<ShopCouponEntity, Long>,
    JpaSpecificationExecutor<ShopCouponEntity> {

  Optional<ShopCouponEntity> findByShopCouponUuid(UUID shopCouponUuid);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT s FROM ShopCouponEntity s WHERE s.shopCouponUuid = :shopCouponUuid")
  Optional<ShopCouponEntity> findByShopCouponUuidForUpdate(
      @Param("shopCouponUuid") UUID shopCouponUuid);

  List<ShopCouponEntity> findAllByShopIdAndCouponTypeAndStatusAndActiveTrueAndDeletedAtIsNull(
      UUID shopId, CouponType couponType, ShopCouponStatus status, Sort sort);

  boolean existsByShopIdAndCouponId(UUID shopId, Long couponId);

  @Modifying(clearAutomatically = true)
  @Query("""
      UPDATE ShopCouponEntity s
      SET s.issuedQuantity = s.issuedQuantity + 1
      WHERE s.id = :shopCouponId
        AND s.active = true
        AND s.deletedAt IS NULL
        AND (s.totalQuantity IS NULL OR s.issuedQuantity < s.totalQuantity)
      """)
  int increaseIssuedQuantity(@Param("shopCouponId") Long shopCouponId);

  @Modifying(clearAutomatically = true)
  @Query("""
      UPDATE ShopCouponEntity s
      SET s.deletedAt = :deletedAt
      WHERE s.id = :shopCouponId
        AND s.deletedAt IS NULL
      """)
  int softDelete(@Param("shopCouponId") Long shopCouponId,
      @Param("deletedAt") LocalDateTime deletedAt);
}
