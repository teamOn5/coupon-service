package com.teamon5.livepick.shopcoupon.application.service;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.dto.ClaimableShopCouponResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponIssueTarget;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ShopCouponQueryService {

  PageResult<ShopCouponSummaryResult> getShopCoupons(ShopCouponSearchCondition condition);

  PageResult<AdminShopCouponSummaryResult> getAdminShopCoupons(
      AdminShopCouponSearchCondition condition);

  ShopCouponDetailResult getShopCoupon(UUID shopId, UUID shopCouponUuid);

  ShopCouponDetailResult getShopCoupon(UUID shopCouponUuid);

  List<ClaimableShopCouponResult> getClaimableShopCoupons(UUID shopId, UUID userId);

  ShopCouponClaimTarget getClaimTarget(UUID shopCouponUuid, LocalDateTime now);

  ShopCouponIssueTarget getIssueTarget(UUID shopCouponUuid, LocalDateTime now);
}
