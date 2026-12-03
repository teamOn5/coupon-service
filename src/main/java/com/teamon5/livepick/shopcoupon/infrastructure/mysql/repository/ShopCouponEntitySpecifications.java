package com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class ShopCouponEntitySpecifications {

  private ShopCouponEntitySpecifications() {
  }

  public static Specification<ShopCouponEntity> searchByShop(UUID shopId, CouponType couponType,
      ShopCouponStatus status) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      predicates.add(cb.equal(root.get("shopId"), shopId));
      predicates.add(cb.isNull(root.get("deletedAt")));
      if (couponType != null) {
        predicates.add(cb.equal(root.get("couponType"), couponType));
      }
      if (status != null) {
        predicates.add(cb.equal(root.get("status"), status));
      }
      return cb.and(predicates.toArray(Predicate[]::new));
    };
  }
}
