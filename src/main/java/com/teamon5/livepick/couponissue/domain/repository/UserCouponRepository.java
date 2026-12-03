package com.teamon5.livepick.couponissue.domain.repository;

import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import java.util.Optional;
import java.util.UUID;

public interface UserCouponRepository {

  UserCoupon save(UserCoupon userCoupon);

  Optional<UserCoupon> findByUserCouponUuid(UUID userCouponUuid);
}
