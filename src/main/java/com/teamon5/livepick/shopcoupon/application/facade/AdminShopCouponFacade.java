package com.teamon5.livepick.shopcoupon.application.facade;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageResult;
import com.msa.common.core.type.UserRole;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminShopCouponFacade {

  private final ShopCouponQueryService shopCouponQueryService;

  public PageResult<AdminShopCouponSummaryResult> getShopCoupons(String userRole,
      AdminShopCouponSearchCondition condition) {
    validateAdmin(userRole);
    return shopCouponQueryService.getAdminShopCoupons(condition);
  }

  private void validateAdmin(String userRole) {
    if (!UserRole.MANAGER.name().equals(userRole)) {
      throw new BusinessException(CommonErrorCode.FORBIDDEN);
    }
  }
}
