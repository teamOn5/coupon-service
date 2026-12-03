package com.teamon5.livepick.shopcoupon.application.service;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;

public interface ShopCouponQueryService {

  PageResult<ShopCouponSummaryResult> getShopCoupons(ShopCouponSearchCondition condition);
}
