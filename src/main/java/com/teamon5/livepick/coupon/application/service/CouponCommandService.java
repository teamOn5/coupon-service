package com.teamon5.livepick.coupon.application.service;

import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;

public interface CouponCommandService {

  CouponResult createCoupon(CouponCreateCommand command);

  CouponResult updateCoupon(CouponUpdateCommand command);
}
