package com.teamon5.livepick.coupon.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CouponRepository {

  Coupon save(Coupon coupon);

  Optional<Coupon> findByCouponUuid(UUID couponUuid);

  PageResult<Coupon> search(List<UUID> couponUuids, DiscountType discountType, String keyword,
      int page, int size);
}
