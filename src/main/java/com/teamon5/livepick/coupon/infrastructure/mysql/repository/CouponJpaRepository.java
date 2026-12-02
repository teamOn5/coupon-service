package com.teamon5.livepick.coupon.infrastructure.mysql.repository;

import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponJpaRepository extends JpaRepository<CouponEntity, Long> {

  Optional<CouponEntity> findByCouponUuid(UUID couponUuid);
}
