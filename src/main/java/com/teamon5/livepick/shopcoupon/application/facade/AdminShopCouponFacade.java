package com.teamon5.livepick.shopcoupon.application.facade;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminShopCouponFacade {

  private final ShopCouponQueryService shopCouponQueryService;

  public PageResult<AdminShopCouponSummaryResult> getShopCoupons(
      AdminShopCouponSearchCondition condition) {
    return shopCouponQueryService.getAdminShopCoupons(condition);
  }
}
