package com.teamon5.livepick.coupon.infrastructure.mysql.repository;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class CouponEntitySpecifications {

  private static final char LIKE_ESCAPE = '\\';

  private CouponEntitySpecifications() {
  }

  public static Specification<CouponEntity> search(List<UUID> couponUuids,
      DiscountType discountType, String keyword) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (couponUuids != null && !couponUuids.isEmpty()) {
        predicates.add(root.get("couponUuid").in(couponUuids));
      }
      if (discountType != null) {
        predicates.add(cb.equal(root.get("discountType"), discountType));
      }
      if (keyword != null && !keyword.isBlank()) {
        predicates.add(nameContains(root, cb, keyword.strip()));
      }
      return cb.and(predicates.toArray(Predicate[]::new));
    };
  }

  // 입력한 %, _ 가 LIKE 와일드카드로 동작하지 않도록 이스케이프한다.
  private static Predicate nameContains(Root<CouponEntity> root, CriteriaBuilder cb,
      String keyword) {
    String escaped = keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    return cb.like(root.get("name"), "%" + escaped + "%", LIKE_ESCAPE);
  }
}
