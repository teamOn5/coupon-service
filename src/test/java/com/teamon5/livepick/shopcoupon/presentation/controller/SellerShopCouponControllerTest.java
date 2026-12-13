package com.teamon5.livepick.shopcoupon.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.facade.SellerShopCouponFacade;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SellerShopCouponController.class)
@Import({GlobalExceptionHandler.class, CommonAuthAutoConfiguration.class})
@ActiveProfiles("test")
class SellerShopCouponControllerTest {

  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 0, 0);
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final UUID USER_ID = UUID.randomUUID();
  private static final String PATH = "/api/v1/seller/coupons/shops/{shopId}";
  private static final String DETAIL_PATH = PATH + "/{shopCouponId}";
  private static final String CREATE_BODY = """
      {
        "couponName": "겨울 니트 20% 할인",
        "couponDescription": "니트 전 상품",
        "discountType": "PERCENT",
        "discountRate": 20,
        "maxDiscountAmount": 5000,
        "minimumOrderAmount": 30000,
        "couponType": "GENERAL",
        "totalQuantity": 500,
        "perUserLimit": 1,
        "startAt": "2026-12-10T00:00:00",
        "endAt": "2026-12-31T14:59:59"
      }
      """;

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ShopCouponQueryService shopCouponQueryService;

  @MockitoBean
  private SellerShopCouponFacade sellerShopCouponFacade;

  @Test
  void 쿠폰_발행에_성공하면_201과_발행_정보를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    UUID couponId = UUID.randomUUID();
    given(sellerShopCouponFacade.createShopCoupon(any(), any()))
        .willReturn(new ShopCouponDetailResult(shopCouponId, SHOP_ID, CouponType.GENERAL, null,
            500, 0, false, 1, START, START.plusDays(21), true, ShopCouponStatus.SCHEDULED,
            START.minusDays(1), coupon(couponId)));

    mockMvc.perform(post(PATH, SHOP_ID)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(CREATE_BODY))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.code").value("COMMON2010"))
        .andExpect(jsonPath("$.data.shopCouponId").value(shopCouponId.toString()))
        .andExpect(jsonPath("$.data.couponId").value(couponId.toString()))
        .andExpect(jsonPath("$.data.status").value("SCHEDULED"));
  }

  @Test
  void 발행_조건에_쿠폰_타입이_없으면_400을_반환한다() throws Exception {
    String body = CREATE_BODY.replace("\"couponType\": \"GENERAL\",", "");

    mockMvc.perform(post(PATH, SHOP_ID)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @Test
  void 판매자_권한이_없으면_403을_반환하고_발행하지_않는다() throws Exception {
    mockMvc.perform(post(PATH, SHOP_ID)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "MEMBER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(CREATE_BODY))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("COMMON4030"));
    verifyNoInteractions(sellerShopCouponFacade);
  }

  @Test
  void 계정_헤더가_없으면_401을_반환하고_발행하지_않는다() throws Exception {
    mockMvc.perform(post(PATH, SHOP_ID)
            .header("X-User-Role", "SELLER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(CREATE_BODY))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("COMMON4010"));
    verifyNoInteractions(sellerShopCouponFacade);
  }

  @Test
  void 쇼핑몰_관리자가_아니면_403을_반환한다() throws Exception {
    given(sellerShopCouponFacade.createShopCoupon(any(), any()))
        .willThrow(new BusinessException(CommonErrorCode.FORBIDDEN));

    mockMvc.perform(post(PATH, SHOP_ID)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(CREATE_BODY))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("COMMON4030"));
  }

  @Test
  void 쿠폰_목록_조회에_성공하면_200과_발행_정보와_쿠폰_정보를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    UUID couponId = UUID.randomUUID();
    given(shopCouponQueryService.getShopCoupons(new ShopCouponSearchCondition(SHOP_ID,
        CouponType.GENERAL, ShopCouponStatus.ISSUING, 1, 10)))
        .willReturn(PageResult.of(List.of(summary(shopCouponId, couponId)), 1, 10, 11));

    mockMvc.perform(get(PATH, SHOP_ID)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER")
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

    mockMvc.perform(get(PATH, SHOP_ID)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER"))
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
    mockMvc.perform(get(PATH, SHOP_ID)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER")
            .param(name, value))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @Test
  void 쇼핑몰_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get(PATH, "not-a-uuid")
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4001"));
  }

  @Test
  void 쿠폰_상세_조회에_성공하면_200과_발행_조건과_쿠폰_정보를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    UUID couponId = UUID.randomUUID();
    given(shopCouponQueryService.getShopCoupon(SHOP_ID, shopCouponId))
        .willReturn(new ShopCouponDetailResult(shopCouponId, SHOP_ID, CouponType.LIVE, 1000, 100,
            30, false, 2, START, START.plusDays(1), true, ShopCouponStatus.ISSUING,
            START.minusDays(1), coupon(couponId)));

    mockMvc.perform(get(DETAIL_PATH, SHOP_ID, shopCouponId)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.shopCouponId").value(shopCouponId.toString()))
        .andExpect(jsonPath("$.data.couponId").value(couponId.toString()))
        .andExpect(jsonPath("$.data.couponType").value("LIVE"))
        .andExpect(jsonPath("$.data.couponName").value("겨울 니트 20% 할인"))
        .andExpect(jsonPath("$.data.couponDescription").value("니트 전 상품"))
        .andExpect(jsonPath("$.data.discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data.discountAmount").isEmpty())
        .andExpect(jsonPath("$.data.discountRate").value(20.00))
        .andExpect(jsonPath("$.data.maxDiscountAmount").value(5000.00))
        .andExpect(jsonPath("$.data.minimumOrderAmount").value(30000.00))
        .andExpect(jsonPath("$.data.unlockViewerCount").value(1000))
        .andExpect(jsonPath("$.data.totalQuantity").value(100))
        .andExpect(jsonPath("$.data.issuedQuantity").value(30))
        .andExpect(jsonPath("$.data.perUserLimit").value(2))
        .andExpect(jsonPath("$.data.startAt").value("2026-12-10T00:00:00"))
        .andExpect(jsonPath("$.data.endAt").value("2026-12-11T00:00:00"))
        .andExpect(jsonPath("$.data.isActive").value(true))
        .andExpect(jsonPath("$.data.status").value("ISSUING"))
        .andExpect(jsonPath("$.data.createdAt").value("2026-12-09T00:00:00"));
  }

  @Test
  void 다른_쇼핑몰의_쿠폰을_상세_조회하면_403을_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    given(shopCouponQueryService.getShopCoupon(SHOP_ID, shopCouponId))
        .willThrow(new BusinessException(ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN));

    mockMvc.perform(get(DETAIL_PATH, SHOP_ID, shopCouponId)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("COUPON4030"));
  }

  @Test
  void 없는_쿠폰을_상세_조회하면_404를_반환한다() throws Exception {
    UUID shopCouponId = UUID.randomUUID();
    given(shopCouponQueryService.getShopCoupon(SHOP_ID, shopCouponId))
        .willThrow(new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND));

    mockMvc.perform(get(DETAIL_PATH, SHOP_ID, shopCouponId)
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("COUPON4041"));
  }

  @Test
  void 발행_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get(DETAIL_PATH, SHOP_ID, "not-a-uuid")
            .header("X-Account-Id", USER_ID.toString())
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4001"));
  }

  private ShopCouponSummaryResult summary(UUID shopCouponId, UUID couponId) {
    return new ShopCouponSummaryResult(shopCouponId, CouponType.GENERAL, null, 500, 120, START,
        START.plusDays(21), ShopCouponStatus.ISSUING, coupon(couponId));
  }

  private CouponResult coupon(UUID couponId) {
    return new CouponResult(couponId, "겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20.00"), new BigDecimal("5000.00"),
        new BigDecimal("30000.00"), START, START);
  }
}
