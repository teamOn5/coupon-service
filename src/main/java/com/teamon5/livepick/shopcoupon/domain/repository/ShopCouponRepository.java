package com.teamon5.livepick.shopcoupon.domain.repository;

import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.util.Optional;
import java.util.UUID;

public interface ShopCouponRepository {

  ShopCoupon save(ShopCoupon shopCoupon);

  Optional<ShopCoupon> findByShopCouponUuid(UUID shopCouponUuid);
}
