package com.teamon5.livepick.coupon.presentation.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.error.BusinessException;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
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

@WebMvcTest(CouponController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class CouponControllerTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CouponQueryService couponQueryService;

  @Test
  void 쿠폰_상세_조회에_성공하면_200과_쿠폰_정보를_반환한다() throws Exception {
    UUID couponId = UUID.randomUUID();
    given(couponQueryService.getCoupon(couponId)).willReturn(new CouponResult(couponId,
        "겨울 니트 20% 할인", "니트 전 상품", DiscountType.PERCENT, null, new BigDecimal("20.00"),
        new BigDecimal("5000.00"), new BigDecimal("30000.00"), NOW, NOW));

    mockMvc.perform(get("/api/v1/coupons/{couponId}", couponId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.couponId").value(couponId.toString()))
        .andExpect(jsonPath("$.data.couponName").value("겨울 니트 20% 할인"))
        .andExpect(jsonPath("$.data.discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data.discountAmount").isEmpty())
        .andExpect(jsonPath("$.data.discountRate").value(20.00))
        .andExpect(jsonPath("$.data.maxDiscountAmount").value(5000.00))
        .andExpect(jsonPath("$.data.minimumOrderAmount").value(30000.00));
  }

  @Test
  void 쿠폰이_없으면_404와_COUPON4040을_반환한다() throws Exception {
    UUID couponId = UUID.randomUUID();
    given(couponQueryService.getCoupon(couponId))
        .willThrow(new BusinessException(CouponErrorCode.COUPON_NOT_FOUND));

    mockMvc.perform(get("/api/v1/coupons/{couponId}", couponId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("COUPON4040"));
  }

  @Test
  void 쿠폰_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get("/api/v1/coupons/{couponId}", "not-a-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4001"));
  }
}
