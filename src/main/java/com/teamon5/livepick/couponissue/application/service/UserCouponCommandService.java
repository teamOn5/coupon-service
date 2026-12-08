package com.teamon5.livepick.couponissue.application.service;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import java.time.LocalDateTime;
import java.util.UUID;

public interface UserCouponCommandService {

  UserCoupon claim(UUID userId, ShopCouponClaimTarget target, CouponResult coupon,
      LocalDateTime now);
}
