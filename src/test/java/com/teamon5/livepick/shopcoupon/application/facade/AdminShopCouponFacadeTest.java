package com.teamon5.livepick.shopcoupon.application.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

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
  void 검색_조건으로_발행_목록을_조회한다() {
    PageResult<AdminShopCouponSummaryResult> expected = PageResult.of(List.of(), 0, 20, 0);
    given(shopCouponQueryService.getAdminShopCoupons(CONDITION)).willReturn(expected);

    PageResult<AdminShopCouponSummaryResult> result = adminShopCouponFacade.getShopCoupons(CONDITION);

    assertThat(result).isEqualTo(expected);
  }
}
