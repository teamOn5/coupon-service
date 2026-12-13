package com.teamon5.livepick.coupon.application.service;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponSearchCondition;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CouponQueryService {

  CouponResult getCoupon(UUID couponUuid);

  PageResult<CouponResult> getCoupons(CouponSearchCondition condition);

  Map<Long, CouponResult> getCouponsByIds(Collection<Long> couponIds);

  Long getCouponId(UUID couponUuid);

  List<Long> getCouponIdsByKeyword(String keyword);
}
