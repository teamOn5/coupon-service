package com.teamon5.livepick.coupon.application.service;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import java.util.UUID;

public interface CouponQueryService {

  CouponResult getCoupon(UUID couponUuid);
}
