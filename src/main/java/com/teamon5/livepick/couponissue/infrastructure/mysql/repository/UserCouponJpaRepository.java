package com.teamon5.livepick.couponissue.infrastructure.mysql.repository;

import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserCouponJpaRepository extends JpaRepository<UserCouponEntity, Long>,
    JpaSpecificationExecutor<UserCouponEntity> {

  Optional<UserCouponEntity> findByUserCouponUuid(UUID userCouponUuid);

  Optional<UserCouponEntity> findByIssueRequestId(UUID issueRequestId);

  long countByShopCouponIdAndUserId(Long shopCouponId, UUID userId);

  @Query("""
      SELECT DISTINCT u.shopCouponId
      FROM UserCouponEntity u
      WHERE u.userId = :userId AND u.shopCouponId IN :shopCouponIds
      """)
  List<Long> findShopCouponIdsByUserId(@Param("userId") UUID userId,
      @Param("shopCouponIds") Collection<Long> shopCouponIds);
}
