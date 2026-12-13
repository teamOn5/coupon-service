package com.teamon5.livepick.couponissue.infrastructure.mysql.repository;

import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class UserCouponEntitySpecifications {

  private UserCouponEntitySpecifications() {
  }

  public static Specification<UserCouponEntity> searchByUser(UUID userId, UUID shopId,
      UserCouponStatus status, LocalDateTime now) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      predicates.add(cb.equal(root.get("userId"), userId));
      if (shopId != null) {
        predicates.add(cb.equal(root.get("shopId"), shopId));
      }
      predicates.add(statusAt(root, cb, status, now));
      return cb.and(predicates.toArray(Predicate[]::new));
    };
  }

  // 만료 시 상태를 바꾸는 처리가 없어 기간이 지난 ISSUED 쿠폰은 EXPIRED로 조회한다.
  private static Predicate statusAt(Root<UserCouponEntity> root, CriteriaBuilder cb,
      UserCouponStatus status, LocalDateTime now) {
    Predicate issued = cb.equal(root.get("status"), UserCouponStatus.ISSUED);
    return switch (status) {
      case ISSUED -> cb.and(issued, cb.greaterThan(root.get("expiresAt"), now));
      case EXPIRED -> cb.or(cb.equal(root.get("status"), UserCouponStatus.EXPIRED),
          cb.and(issued, cb.lessThanOrEqualTo(root.get("expiresAt"), now)));
      default -> cb.equal(root.get("status"), status);
    };
  }
}
