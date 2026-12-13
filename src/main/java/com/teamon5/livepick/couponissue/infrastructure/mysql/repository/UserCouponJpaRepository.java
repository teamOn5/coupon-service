package com.teamon5.livepick.couponissue.infrastructure.mysql.repository;

import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserCouponJpaRepository extends JpaRepository<UserCouponEntity, Long>,
    JpaSpecificationExecutor<UserCouponEntity> {

  Optional<UserCouponEntity> findByUserCouponUuid(UUID userCouponUuid);

  Optional<UserCouponEntity> findByIssueRequestId(UUID issueRequestId);

  // 상태를 조건으로 확인하고 바꾸는 흐름은 행 잠금으로 직렬화한다. 잠금 없이 읽으면
  // 반복 읽기 격리에서 경합한 요청이 예전 상태를 보게 된다.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT u FROM UserCouponEntity u WHERE u.userCouponUuid = :userCouponUuid")
  Optional<UserCouponEntity> findForUpdateByUserCouponUuid(
      @Param("userCouponUuid") UUID userCouponUuid);

  // 한 주문의 쿠폰은 여러 장이므로 주문 ID로 묶어 함께 잠근다.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT u FROM UserCouponEntity u WHERE u.orderId = :orderId")
  List<UserCouponEntity> findForUpdateByOrderId(@Param("orderId") UUID orderId);

  List<UserCouponEntity> findByStatusAndReservedAtBefore(UserCouponStatus status,
      LocalDateTime reservedAt);

  long countByShopCouponIdAndUserId(Long shopCouponId, UUID userId);

  @Query("""
      SELECT DISTINCT u.shopCouponId
      FROM UserCouponEntity u
      WHERE u.userId = :userId AND u.shopCouponId IN :shopCouponIds
      """)
  List<Long> findShopCouponIdsByUserId(@Param("userId") UUID userId,
      @Param("shopCouponIds") Collection<Long> shopCouponIds);
}
