package com.teamon5.livepick.couponissue.presentation.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSearchCondition;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSummaryResult;
import com.teamon5.livepick.couponissue.application.service.UserCouponQueryService;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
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

@WebMvcTest(UserCouponController.class)
@Import({GlobalExceptionHandler.class, CommonAuthAutoConfiguration.class})
@ActiveProfiles("test")
class UserCouponControllerTest {

  private static final String PATH = "/api/v1/coupons/me";
  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final LocalDateTime ISSUED_AT = LocalDateTime.of(2026, 12, 12, 3, 0);

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private UserCouponQueryService userCouponQueryService;

  @Test
  void 목록_조회에_성공하면_200과_쿠폰_정보와_예상_할인액을_반환한다() throws Exception {
    UUID userCouponId = UUID.randomUUID();
    given(userCouponQueryService.getMyCoupons(new UserCouponSearchCondition(USER_ID, SHOP_ID,
        UserCouponStatus.ISSUED, new BigDecimal("35000"), 1, 10)))
        .willReturn(PageResult.of(List.of(summary(userCouponId)), 1, 10, 11));

    mockMvc.perform(get(PATH)
            .header("X-Account-Id", USER_ID)
            .param("status", "ISSUED")
            .param("shopId", SHOP_ID.toString())
            .param("orderAmount", "35000")
            .param("page", "1")
            .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.content[0].userCouponId").value(userCouponId.toString()))
        .andExpect(jsonPath("$.data.content[0].shopId").value(SHOP_ID.toString()))
        .andExpect(jsonPath("$.data.content[0].couponName").value("겨울 니트 20% 할인"))
        .andExpect(jsonPath("$.data.content[0].discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data.content[0].discountAmount").isEmpty())
        .andExpect(jsonPath("$.data.content[0].discountRate").value(20))
        .andExpect(jsonPath("$.data.content[0].maxDiscountAmount").value(5000))
        .andExpect(jsonPath("$.data.content[0].minimumOrderAmount").value(30000))
        .andExpect(jsonPath("$.data.content[0].status").value("ISSUED"))
        .andExpect(jsonPath("$.data.content[0].issuedAt").value("2026-12-12T03:00:00"))
        .andExpect(jsonPath("$.data.content[0].expiresAt").value("2026-12-31T03:00:00"))
        .andExpect(jsonPath("$.data.content[0].usable").value(true))
        .andExpect(jsonPath("$.data.content[0].expectedDiscountAmount").value(5000))
        .andExpect(jsonPath("$.data.page").value(1))
        .andExpect(jsonPath("$.data.size").value(10))
        .andExpect(jsonPath("$.data.totalElements").value(11));
  }

  @Test
  void 조회_조건이_없으면_ISSUED와_기본_페이지로_조회한다() throws Exception {
    given(userCouponQueryService.getMyCoupons(new UserCouponSearchCondition(USER_ID, null,
        UserCouponStatus.ISSUED, null, 0, 20)))
        .willReturn(PageResult.of(List.of(), 0, 20, 0));

    mockMvc.perform(get(PATH).header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content").isEmpty())
        .andExpect(jsonPath("$.data.page").value(0))
        .andExpect(jsonPath("$.data.size").value(20));
  }

  @ParameterizedTest
  @CsvSource({
      "status, RESERVED",
      "status, UNKNOWN",
      "orderAmount, -1",
      "orderAmount, 0.001",
      "page, -1",
      "size, 0",
      "size, 101"
  })
  void 조회_조건이_잘못되면_400을_반환한다(String name, String value) throws Exception {
    mockMvc.perform(get(PATH).header("X-Account-Id", USER_ID).param(name, value))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @Test
  void 계정_ID가_UUID_형식이_아니면_비로그인으로_보고_401을_반환한다() throws Exception {
    given(userCouponQueryService.getMyCoupons(new UserCouponSearchCondition(null, null,
        UserCouponStatus.ISSUED, null, 0, 20)))
        .willThrow(new BusinessException(CommonErrorCode.UNAUTHORIZED));

    mockMvc.perform(get(PATH).header("X-Account-Id", "not-a-uuid"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("COMMON4010"));
  }

  @Test
  void 로그인하지_않으면_401을_반환한다() throws Exception {
    given(userCouponQueryService.getMyCoupons(new UserCouponSearchCondition(null, null,
        UserCouponStatus.ISSUED, null, 0, 20)))
        .willThrow(new BusinessException(CommonErrorCode.UNAUTHORIZED));

    mockMvc.perform(get(PATH))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("COMMON4010"));
  }

  private UserCouponSummaryResult summary(UUID userCouponId) {
    CouponSnapshot coupon = new CouponSnapshot("겨울 니트 20% 할인", null, DiscountType.PERCENT,
        null, new BigDecimal("20"), new BigDecimal("5000"), new BigDecimal("30000"));
    return new UserCouponSummaryResult(userCouponId, SHOP_ID, coupon, UserCouponStatus.ISSUED,
        ISSUED_AT, ISSUED_AT.plusDays(19), true, new BigDecimal("5000"));
  }
}
