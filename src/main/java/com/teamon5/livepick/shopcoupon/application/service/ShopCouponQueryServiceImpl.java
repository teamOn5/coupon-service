package com.teamon5.livepick.shopcoupon.application.service;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopCouponQueryServiceImpl implements ShopCouponQueryService {

  private final ShopCouponRepository shopCouponRepository;
  private final CouponQueryService couponQueryService;

  @Override
  public PageResult<ShopCouponSummaryResult> getShopCoupons(ShopCouponSearchCondition condition) {
    PageResult<ShopCoupon> shopCoupons = shopCouponRepository.searchByShop(condition.shopId(),
        condition.couponType(), condition.status(), condition.page(), condition.size());
    Map<Long, CouponResult> coupons = couponQueryService.getCouponsByIds(
        shopCoupons.content().stream().map(ShopCoupon::getCouponId).toList());
    return shopCoupons.map(shopCoupon ->
        ShopCouponSummaryResult.of(shopCoupon, coupons.get(shopCoupon.getCouponId())));
  }
}
