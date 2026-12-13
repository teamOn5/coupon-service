package com.teamon5.livepick.coupon.infrastructure.mysql.repository;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CouponJpaRepository extends JpaRepository<CouponEntity, Long>,
    JpaSpecificationExecutor<CouponEntity> {

  Optional<CouponEntity> findByCouponUuid(UUID couponUuid);

  // 엔티티 전체를 덮어쓰면 동시에 다른 필드를 수정한 요청의 변경이 사라지므로 요청한 필드만 바꾼다.
  // 수정 시각은 UPDATE 전에 구하므로, 늦게 실행된 요청이 더 이른 시각으로 되돌리지 않게 큰 값을 남긴다.
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("""
      UPDATE CouponEntity c
      SET c.name = COALESCE(:name, c.name),
          c.description = COALESCE(:description, c.description),
          c.minimumOrderAmount = COALESCE(:minimumOrderAmount, c.minimumOrderAmount),
          c.updatedAt = CASE WHEN c.updatedAt > :updatedAt THEN c.updatedAt ELSE :updatedAt END
      WHERE c.couponUuid = :couponUuid
      """)
  int updateDetails(@Param("couponUuid") UUID couponUuid, @Param("name") String name,
      @Param("description") String description,
      @Param("minimumOrderAmount") BigDecimal minimumOrderAmount,
      @Param("updatedAt") LocalDateTime updatedAt);

  // 할인 필드는 유형에 따라 함께 맞아야 하므로 한 문장으로 묶음 전체를 바꾼다.
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("""
      UPDATE CouponEntity c
      SET c.discountType = :discountType,
          c.discountAmount = :discountAmount,
          c.discountRate = :discountRate,
          c.maxDiscountAmount = :maxDiscountAmount,
          c.updatedAt = CASE WHEN c.updatedAt > :updatedAt THEN c.updatedAt ELSE :updatedAt END
      WHERE c.couponUuid = :couponUuid
      """)
  int updateDiscount(@Param("couponUuid") UUID couponUuid,
      @Param("discountType") DiscountType discountType,
      @Param("discountAmount") BigDecimal discountAmount,
      @Param("discountRate") BigDecimal discountRate,
      @Param("maxDiscountAmount") BigDecimal maxDiscountAmount,
      @Param("updatedAt") LocalDateTime updatedAt);
}
