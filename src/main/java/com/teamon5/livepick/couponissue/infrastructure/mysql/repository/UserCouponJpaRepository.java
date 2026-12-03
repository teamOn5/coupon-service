package com.teamon5.livepick.couponissue.infrastructure.mysql.repository;

import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCouponJpaRepository extends JpaRepository<UserCouponEntity, Long> {

  Optional<UserCouponEntity> findByUserCouponUuid(UUID userCouponUuid);
}
