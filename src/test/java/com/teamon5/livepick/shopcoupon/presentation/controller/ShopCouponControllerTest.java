package com.teamon5.livepick.shopcoupon.presentation.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ClaimableShopCouponResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ShopCouponController.class)
@Import({GlobalExceptionHandler.class, CommonAuthAutoConfiguration.class})
@ActiveProfiles("test")
class ShopCouponControllerTest {

  private static final LocalDateTime END = LocalDateTime.of(2026, 12, 31, 23, 59, 59);
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final String PATH = "/api/v1/coupons/shops/{shopId}";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ShopCouponQueryService shopCouponQueryService;

  @Test
  void 로그인_사용자는_받을_수_있는_쿠폰과_받음_여부를_200으로_받는다() throws Exception {
    UUID userId = UUID.randomUUID();
    UUID shopCouponId = UUID.randomUUID();
    given(shopCouponQueryService.getClaimableShopCoupons(SHOP_ID, userId))
        .willReturn(List.of(claimable(shopCouponId, false, true)));

    mockMvc.perform(get(PATH, SHOP_ID).header("X-Account-Id", userId.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data[0].shopCouponId").value(shopCouponId.toString()))
        .andExpect(jsonPath("$.data[0].couponName").value("겨울 니트 20% 할인"))
        .andExpect(jsonPath("$.data[0].couponDescription").value("니트 전 상품"))
        .andExpect(jsonPath("$.data[0].discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data[0].discountAmount").isEmpty())
        .andExpect(jsonPath("$.data[0].discountRate").value(20.00))
        .andExpect(jsonPath("$.data[0].maxDiscountAmount").value(5000.00))
        .andExpect(jsonPath("$.data[0].minimumOrderAmount").value(30000.00))
        .andExpect(jsonPath("$.data[0].endAt").value("2026-12-31T23:59:59"))
        .andExpect(jsonPath("$.data[0].soldOut").value(false))
        .andExpect(jsonPath("$.data[0].isClaimed").value(true))
        .andExpect(jsonPath("$.data[0].couponId").doesNotExist());
  }

  @Test
  void 비로그인이면_사용자_없이_조회한다() throws Exception {
    given(shopCouponQueryService.getClaimableShopCoupons(SHOP_ID, null))
        .willReturn(List.of(claimable(UUID.randomUUID(), true, false)));

    mockMvc.perform(get(PATH, SHOP_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].soldOut").value(true))
        .andExpect(jsonPath("$.data[0].isClaimed").value(false));
  }

  @Test
  void 받을_수_있는_쿠폰이_없으면_빈_목록을_반환한다() throws Exception {
    given(shopCouponQueryService.getClaimableShopCoupons(SHOP_ID, null)).willReturn(List.of());

    mockMvc.perform(get(PATH, SHOP_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").isEmpty());
  }

  @Test
  void 쇼핑몰_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get(PATH, "not-a-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4001"));
  }

  @Test
  void 계정_ID가_UUID_형식이_아니면_비로그인으로_조회한다() throws Exception {
    given(shopCouponQueryService.getClaimableShopCoupons(SHOP_ID, null)).willReturn(List.of());

    mockMvc.perform(get(PATH, SHOP_ID).header("X-Account-Id", "not-a-uuid"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").isEmpty());
  }

  private ClaimableShopCouponResult claimable(UUID shopCouponId, boolean soldOut,
      boolean claimed) {
    CouponResult coupon = new CouponResult(UUID.randomUUID(), "겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20.00"), new BigDecimal("5000.00"),
        new BigDecimal("30000.00"), END, END);
    return new ClaimableShopCouponResult(shopCouponId, END, soldOut, claimed, coupon);
  }
}
