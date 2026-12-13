package com.teamon5.livepick.shopcoupon.application.service;

import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponUpdateCommand;
import java.util.UUID;

public interface ShopCouponCommandService {

  ShopCouponDetailResult createShopCoupon(ShopCouponCreateCommand command);

  ShopCouponDetailResult updateShopCoupon(UUID shopId, UUID shopCouponUuid,
      ShopCouponUpdateCommand command);

  void deleteShopCoupon(UUID shopId, UUID shopCouponUuid);

  void lockForIssue(UUID shopCouponUuid);

  void increaseIssuedQuantity(Long shopCouponId);
}
