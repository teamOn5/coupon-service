package com.teamon5.livepick.coupon.infrastructure.mysql.repository;

import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CouponJpaRepository extends JpaRepository<CouponEntity, Long>,
    JpaSpecificationExecutor<CouponEntity> {

  Optional<CouponEntity> findByCouponUuid(UUID couponUuid);
}
