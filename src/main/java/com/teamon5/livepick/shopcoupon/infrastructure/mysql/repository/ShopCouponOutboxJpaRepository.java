package com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository;

import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponOutboxEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopCouponOutboxJpaRepository extends JpaRepository<ShopCouponOutboxEntity, Long> {

  List<ShopCouponOutboxEntity> findTop100ByPublishedAtIsNullOrderByIdAsc();
}
