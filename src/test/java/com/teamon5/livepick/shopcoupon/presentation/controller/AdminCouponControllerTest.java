package com.teamon5.livepick.shopcoupon.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.facade.AdminShopCouponFacade;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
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

@WebMvcTest(AdminCouponController.class)
@Import({GlobalExceptionHandler.class, CommonAuthAutoConfiguration.class})
@ActiveProfiles("test")
class AdminCouponControllerTest {

  private static final String PATH = "/api/v1/admin/coupons";
  private static final String ACCOUNT_ID = UUID.randomUUID().toString();
  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 0, 0);
  private static final UUID SHOP_ID = UUID.randomUUID();

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AdminShopCouponFacade adminShopCouponFacade;

  @Test
  void 관리자가_조회하면_200과_발행_정보와_쿠폰_정보를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    UUID couponId = UUID.randomUUID();
    given(adminShopCouponFacade.getShopCoupons(any()))
        .willReturn(PageResult.of(List.of(summary(shopCouponId, couponId, null)), 0, 20, 1));

    mockMvc.perform(get(PATH)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.content[0].shopCouponId").value(shopCouponId.toString()))
        .andExpect(jsonPath("$.data.content[0].shopId").value(SHOP_ID.toString()))
        .andExpect(jsonPath("$.data.content[0].couponId").value(couponId.toString()))
        .andExpect(jsonPath("$.data.content[0].couponType").value("GENERAL"))
        .andExpect(jsonPath("$.data.content[0].couponName").value("겨울 니트 20% 할인"))
        .andExpect(jsonPath("$.data.content[0].discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data.content[0].discountRate").value(20.00))
        .andExpect(jsonPath("$.data.content[0].totalQuantity").value(500))
        .andExpect(jsonPath("$.data.content[0].issuedQuantity").value(120))
        .andExpect(jsonPath("$.data.content[0].status").value("ISSUING"))
        .andExpect(jsonPath("$.data.content[0].deletedAt").isEmpty())
        .andExpect(jsonPath("$.data.content[0].couponDescription").doesNotExist())
        .andExpect(jsonPath("$.data.totalElements").value(1));
  }

  @Test
  void 삭제된_발행은_deletedAt을_포함해서_반환한다() throws Exception {
    LocalDateTime deletedAt = LocalDateTime.of(2026, 12, 9, 12, 0);
    given(adminShopCouponFacade.getShopCoupons(any()))
        .willReturn(PageResult.of(
            List.of(summary(UUID.randomUUID(), UUID.randomUUID(), deletedAt)), 0, 20, 1));

    mockMvc.perform(get(PATH)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .param("includeDeleted", "true"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content[0].deletedAt").value("2026-12-09T12:00:00"));
  }

  @Test
  void 검색_조건을_그대로_전달한다() throws Exception {
    given(adminShopCouponFacade.getShopCoupons(
        new AdminShopCouponSearchCondition(SHOP_ID, CouponType.GENERAL, ShopCouponStatus.ISSUING,
            "니트", true, 1, 10)))
        .willReturn(PageResult.of(List.of(), 1, 10, 0));

    mockMvc.perform(get(PATH)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .param("shopId", SHOP_ID.toString())
            .param("couponType", "GENERAL")
            .param("status", "ISSUING")
            .param("keyword", "니트")
            .param("includeDeleted", "true")
            .param("page", "1")
            .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content").isEmpty());
  }

  @Test
  void 조회_조건이_없으면_기본_페이지로_조회한다() throws Exception {
    given(adminShopCouponFacade.getShopCoupons(
        new AdminShopCouponSearchCondition(null, null, null, null, false, 0, 20)))
        .willReturn(PageResult.of(List.of(), 0, 20, 0));

    mockMvc.perform(get(PATH)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.page").value(0))
        .andExpect(jsonPath("$.data.size").value(20));
  }

  @Test
  void 관리자가_아니면_403을_반환하고_조회하지_않는다() throws Exception {
    mockMvc.perform(get(PATH)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MEMBER"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("COMMON4030"));
    verifyNoInteractions(adminShopCouponFacade);
  }

  @Test
  void 계정_헤더가_없으면_401을_반환하고_조회하지_않는다() throws Exception {
    mockMvc.perform(get(PATH).header("X-User-Role", "MANAGER"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("COMMON4010"));
    verifyNoInteractions(adminShopCouponFacade);
  }

  @Test
  void 조회_조건이_잘못되면_400을_반환한다() throws Exception {
    mockMvc.perform(get(PATH)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .param("size", "101"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @Test
  void 쇼핑몰_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get(PATH)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .param("shopId", "not-a-uuid"))
        .andExpect(status().isBadRequest());
  }

  private AdminShopCouponSummaryResult summary(UUID shopCouponId, UUID couponId,
      LocalDateTime deletedAt) {
    CouponResult coupon = new CouponResult(couponId, "겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20"), new BigDecimal("5000"),
        new BigDecimal("30000"), START, START);
    return new AdminShopCouponSummaryResult(shopCouponId, SHOP_ID, CouponType.GENERAL, null, 500,
        120, START, START.plusDays(21), ShopCouponStatus.ISSUING, deletedAt, coupon);
  }
}
