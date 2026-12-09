package com.teamon5.livepick.shopcoupon.application.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdminShopCouponFacadeTest {

  private static final AdminShopCouponSearchCondition CONDITION =
      new AdminShopCouponSearchCondition(null, null, null, null, false, 0, 20);

  private final ShopCouponQueryService shopCouponQueryService = mock(ShopCouponQueryService.class);
  private final AdminShopCouponFacade adminShopCouponFacade =
      new AdminShopCouponFacade(shopCouponQueryService);

  @Test
  void 관리자_권한이면_발행_목록을_조회한다() {
    PageResult<AdminShopCouponSummaryResult> expected = PageResult.of(List.of(), 0, 20, 0);
    given(shopCouponQueryService.getAdminShopCoupons(CONDITION)).willReturn(expected);

    PageResult<AdminShopCouponSummaryResult> result =
        adminShopCouponFacade.getShopCoupons("MANAGER", CONDITION);

    assertThat(result).isEqualTo(expected);
  }

  @Test
  void 관리자_권한이_아니면_FORBIDDEN_예외가_발생하고_조회하지_않는다() {
    assertThatThrownBy(() -> adminShopCouponFacade.getShopCoupons("MEMBER", CONDITION))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(CommonErrorCode.FORBIDDEN);
    verifyNoInteractions(shopCouponQueryService);
  }

  @Test
  void 권한_정보가_없으면_FORBIDDEN_예외가_발생하고_조회하지_않는다() {
    assertThatThrownBy(() -> adminShopCouponFacade.getShopCoupons(null, CONDITION))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(CommonErrorCode.FORBIDDEN);
    verifyNoInteractions(shopCouponQueryService);
  }
}
