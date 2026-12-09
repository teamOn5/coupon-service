package com.teamon5.livepick.shopcoupon.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShopCouponRepository {

  ShopCoupon save(ShopCoupon shopCoupon);

  Optional<ShopCoupon> findByShopCouponUuid(UUID shopCouponUuid);

  Optional<ShopCoupon> findByShopCouponUuidForUpdate(UUID shopCouponUuid);

  PageResult<ShopCoupon> searchByShop(UUID shopId, CouponType couponType,
      ShopCouponStatus status, int page, int size);

  PageResult<ShopCoupon> searchAll(UUID shopId, CouponType couponType, ShopCouponStatus status,
      List<Long> couponIds, boolean includeDeleted, int page, int size);

  List<ShopCoupon> findActiveByShop(UUID shopId, CouponType couponType, ShopCouponStatus status);

  boolean existsByShopIdAndCouponId(UUID shopId, Long couponId);

  boolean increaseIssuedQuantity(Long shopCouponId);

  boolean softDelete(Long shopCouponId, LocalDateTime deletedAt);
}
