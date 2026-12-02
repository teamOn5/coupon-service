package com.teamon5.livepick.coupon.domain.repository;

import com.teamon5.livepick.coupon.domain.model.Coupon;
import java.util.Optional;
import java.util.UUID;

public interface CouponRepository {

  void save(Coupon coupon);

  Optional<Coupon> findByCouponUuid(UUID couponUuid);
}
