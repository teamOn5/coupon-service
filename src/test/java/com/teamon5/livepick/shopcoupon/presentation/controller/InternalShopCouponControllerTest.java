package com.teamon5.livepick.shopcoupon.presentation.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.error.BusinessException;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(InternalShopCouponController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class InternalShopCouponControllerTest {

  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 20, 0, 0);
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final String PATH = "/internal/v1/coupons/shops/{shopCouponId}";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ShopCouponQueryService shopCouponQueryService;

  @Test
  void 내부_상세_조회에_성공하면_200과_발행_조건과_쿠폰_정보를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    given(shopCouponQueryService.getShopCoupon(shopCouponId))
        .willReturn(new ShopCouponDetailResult(shopCouponId, SHOP_ID, CouponType.LIVE, 1000, 100,
            12, false, 1, START, START.plusHours(14), true, ShopCouponStatus.ISSUING,
            START.minusDays(1), coupon()));

    mockMvc.perform(get(PATH, shopCouponId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.shopCouponId").value(shopCouponId.toString()))
        .andExpect(jsonPath("$.data.shopId").value(SHOP_ID.toString()))
        .andExpect(jsonPath("$.data.couponType").value("LIVE"))
        .andExpect(jsonPath("$.data.unlockViewerCount").value(1000))
        .andExpect(jsonPath("$.data.couponName").value("라이브 한정 3,000원"))
        .andExpect(jsonPath("$.data.couponDescription").isEmpty())
        .andExpect(jsonPath("$.data.discountType").value("FIXED"))
        .andExpect(jsonPath("$.data.discountAmount").value(3000.00))
        .andExpect(jsonPath("$.data.discountRate").isEmpty())
        .andExpect(jsonPath("$.data.maxDiscountAmount").isEmpty())
        .andExpect(jsonPath("$.data.minimumOrderAmount").value(30000.00))
        .andExpect(jsonPath("$.data.totalQuantity").value(100))
        .andExpect(jsonPath("$.data.issuedQuantity").value(12))
        .andExpect(jsonPath("$.data.perUserLimit").value(1))
        .andExpect(jsonPath("$.data.startAt").value("2026-12-20T00:00:00"))
        .andExpect(jsonPath("$.data.endAt").value("2026-12-20T14:00:00"))
        .andExpect(jsonPath("$.data.isActive").value(true))
        .andExpect(jsonPath("$.data.soldOut").value(false))
        .andExpect(jsonPath("$.data.couponId").doesNotExist())
        .andExpect(jsonPath("$.data.status").doesNotExist());
  }

  @Test
  void 없는_쿠폰을_내부_상세_조회하면_404를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    given(shopCouponQueryService.getShopCoupon(shopCouponId))
        .willThrow(new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND));

    mockMvc.perform(get(PATH, shopCouponId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("COUPON4041"));
  }

  @Test
  void 발행_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get(PATH, "not-a-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4001"));
  }

  private CouponResult coupon() {
    return new CouponResult(UUID.randomUUID(), "라이브 한정 3,000원", null, DiscountType.FIXED,
        new BigDecimal("3000.00"), null, null, new BigDecimal("30000.00"), START, START);
  }
}
