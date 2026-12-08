package com.teamon5.livepick.shopcoupon.application.service;

import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;

public interface ShopCouponCommandService {

  ShopCouponDetailResult createShopCoupon(ShopCouponCreateCommand command);

  void increaseIssuedQuantity(Long shopCouponId);
}
