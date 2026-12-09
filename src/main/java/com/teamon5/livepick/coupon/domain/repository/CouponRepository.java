package com.teamon5.livepick.coupon.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CouponRepository {

  Coupon save(Coupon coupon);

  Optional<Coupon> findByCouponUuid(UUID couponUuid);

  List<Coupon> findAllByIds(Collection<Long> ids);

  List<Coupon> findAllByNameKeyword(String keyword);

  PageResult<Coupon> search(List<UUID> couponUuids, DiscountType discountType, String keyword,
      int page, int size);

  boolean updateDetails(UUID couponUuid, String name, String description,
      BigDecimal minimumOrderAmount);

  boolean updateDiscount(UUID couponUuid, DiscountType discountType, BigDecimal discountAmount,
      BigDecimal discountRate, BigDecimal maxDiscountAmount);
}
