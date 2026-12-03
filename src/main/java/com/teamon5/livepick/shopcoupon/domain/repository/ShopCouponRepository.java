package com.teamon5.livepick.shopcoupon.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.util.Optional;
import java.util.UUID;

public interface ShopCouponRepository {

  ShopCoupon save(ShopCoupon shopCoupon);

  Optional<ShopCoupon> findByShopCouponUuid(UUID shopCouponUuid);

  PageResult<ShopCoupon> searchByShop(UUID shopId, CouponType couponType,
      ShopCouponStatus status, int page, int size);
}
