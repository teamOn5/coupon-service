package com.teamon5.livepick.shopcoupon.application.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.type.ShopRole;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.client.ShopAuthorizationClient;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponCommandService;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SellerShopCouponFacadeTest {

  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final UUID USER_ID = UUID.randomUUID();

  private final ShopAuthorizationClient shopAuthorizationClient =
      mock(ShopAuthorizationClient.class);
  private final ShopCouponCommandService shopCouponCommandService =
      mock(ShopCouponCommandService.class);
  private final SellerShopCouponFacade facade =
      new SellerShopCouponFacade(shopAuthorizationClient, shopCouponCommandService);

  @Test
  void 쇼핑몰_관리자이면_발행을_위임한다() {
    ShopCouponCreateCommand command = command();
    ShopCouponDetailResult expected = mock(ShopCouponDetailResult.class);
    given(shopAuthorizationClient.findShopRole(SHOP_ID, USER_ID))
        .willReturn(Optional.of(ShopRole.MEMBER));
    given(shopCouponCommandService.createShopCoupon(command)).willReturn(expected);

    assertThat(facade.createShopCoupon(USER_ID, command)).isEqualTo(expected);
  }

  @Test
  void 쇼핑몰_관리자가_아니면_403으로_막고_발행하지_않는다() {
    given(shopAuthorizationClient.findShopRole(SHOP_ID, USER_ID)).willReturn(Optional.empty());

    assertThatThrownBy(() -> facade.createShopCoupon(USER_ID, command()))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(CommonErrorCode.FORBIDDEN));
    verify(shopCouponCommandService, never()).createShopCoupon(any());
  }

  private ShopCouponCreateCommand command() {
    return new ShopCouponCreateCommand(SHOP_ID, null, "겨울 니트 20% 할인", null,
        DiscountType.PERCENT, null, new BigDecimal("20"), null, null, CouponType.GENERAL, null,
        500, 1, LocalDateTime.of(2026, 12, 10, 0, 0), LocalDateTime.of(2026, 12, 31, 14, 59));
  }
}
