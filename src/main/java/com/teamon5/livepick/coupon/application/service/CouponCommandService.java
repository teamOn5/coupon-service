package com.teamon5.livepick.coupon.application.service;

import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;

public interface CouponCommandService {

  CouponResult createCoupon(CouponCreateCommand command);
}
