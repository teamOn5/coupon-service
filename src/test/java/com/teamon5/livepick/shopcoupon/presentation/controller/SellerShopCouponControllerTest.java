package com.teamon5.livepick.shopcoupon.presentation.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SellerShopCouponController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class SellerShopCouponControllerTest {

  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 0, 0);
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final String PATH = "/api/v1/seller/shops/{shopId}/coupons";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ShopCouponQueryService shopCouponQueryService;

  @Test
  void 쿠폰_목록_조회에_성공하면_200과_발행_정보와_쿠폰_정보를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    UUID couponId = UUID.randomUUID();
    given(shopCouponQueryService.getShopCoupons(new ShopCouponSearchCondition(SHOP_ID,
        CouponType.GENERAL, ShopCouponStatus.ISSUING, 1, 10)))
        .willReturn(PageResult.of(List.of(summary(shopCouponId, couponId)), 1, 10, 11));

    mockMvc.perform(get(PATH, SHOP_ID)
            .param("couponType", "GENERAL")
            .param("status", "ISSUING")
            .param("page", "1")
            .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.content[0].shopCouponId").value(shopCouponId.toString()))
        .andExpect(jsonPath("$.data.content[0].couponId").value(couponId.toString()))
        .andExpect(jsonPath("$.data.content[0].couponType").value("GENERAL"))
        .andExpect(jsonPath("$.data.content[0].couponName").value("겨울 니트 20% 할인"))
        .andExpect(jsonPath("$.data.content[0].discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data.content[0].discountAmount").isEmpty())
        .andExpect(jsonPath("$.data.content[0].discountRate").value(20.00))
        .andExpect(jsonPath("$.data.content[0].maxDiscountAmount").value(5000.00))
        .andExpect(jsonPath("$.data.content[0].minimumOrderAmount").value(30000.00))
        .andExpect(jsonPath("$.data.content[0].unlockViewerCount").isEmpty())
        .andExpect(jsonPath("$.data.content[0].totalQuantity").value(500))
        .andExpect(jsonPath("$.data.content[0].issuedQuantity").value(120))
        .andExpect(jsonPath("$.data.content[0].status").value("ISSUING"))
        .andExpect(jsonPath("$.data.content[0].couponDescription").doesNotExist())
        .andExpect(jsonPath("$.data.page").value(1))
        .andExpect(jsonPath("$.data.size").value(10))
        .andExpect(jsonPath("$.data.totalElements").value(11));
  }

  @Test
  void 조회_조건이_없으면_기본_페이지로_조회한다() throws Exception {
    given(shopCouponQueryService.getShopCoupons(
        new ShopCouponSearchCondition(SHOP_ID, null, null, 0, 20)))
        .willReturn(PageResult.of(List.of(), 0, 20, 0));

    mockMvc.perform(get(PATH, SHOP_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content").isEmpty())
        .andExpect(jsonPath("$.data.page").value(0))
        .andExpect(jsonPath("$.data.size").value(20));
  }

  @ParameterizedTest
  @CsvSource({
      "couponType, UNKNOWN",
      "status, UNKNOWN",
      "page, -1",
      "size, 0",
      "size, 101"
  })
  void 조회_조건이_잘못되면_400을_반환한다(String name, String value) throws Exception {
    mockMvc.perform(get(PATH, SHOP_ID).param(name, value))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @Test
  void 쇼핑몰_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get(PATH, "not-a-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4001"));
  }

  private ShopCouponSummaryResult summary(UUID shopCouponId, UUID couponId) {
    CouponResult coupon = new CouponResult(couponId, "겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20.00"), new BigDecimal("5000.00"),
        new BigDecimal("30000.00"), START, START);
    return new ShopCouponSummaryResult(shopCouponId, CouponType.GENERAL, null, 500, 120, START,
        START.plusDays(21), ShopCouponStatus.ISSUING, coupon);
  }
}
