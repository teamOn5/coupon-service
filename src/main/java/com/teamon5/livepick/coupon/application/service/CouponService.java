package com.teamon5.livepick.coupon.application.service;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import java.util.UUID;

public interface CouponService {

  CouponResult getCoupon(UUID couponUuid);
}
