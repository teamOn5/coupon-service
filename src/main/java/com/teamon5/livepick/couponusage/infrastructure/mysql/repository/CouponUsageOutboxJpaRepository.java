package com.teamon5.livepick.couponusage.infrastructure.mysql.repository;

import com.teamon5.livepick.couponusage.infrastructure.mysql.entity.CouponUsageOutboxEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponUsageOutboxJpaRepository extends JpaRepository<CouponUsageOutboxEntity, Long> {

  List<CouponUsageOutboxEntity> findTop100ByPublishedAtIsNullOrderByIdAsc();
}
