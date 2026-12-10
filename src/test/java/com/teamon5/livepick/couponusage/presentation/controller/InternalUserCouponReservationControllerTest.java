package com.teamon5.livepick.couponusage.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.error.BusinessException;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponusage.application.dto.UserCouponReservationResult;
import com.teamon5.livepick.couponusage.application.service.UserCouponUsageService;
import com.teamon5.livepick.couponusage.domain.exception.CouponUsageErrorCode;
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

@WebMvcTest(InternalUserCouponReservationController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class InternalUserCouponReservationControllerTest {

  private static final String PATH = "/internal/v1/user-coupons/{userCouponId}/reservations";
  private static final String BODY = """
      {
        "orderId": "%s",
        "userId": "%s",
        "shopId": "%s",
        "orderAmount": 49900
      }
      """;

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private UserCouponUsageService userCouponUsageService;

  @Test
  void 예약에_성공하면_200과_상태와_할인액을_반환한다() throws Exception {
    UUID userCouponId = UUID.randomUUID();
    LocalDateTime reservedAt = LocalDateTime.of(2026, 12, 20, 12, 0);
    given(userCouponUsageService.reserve(any(), any(), any(), any(), any(), any()))
        .willReturn(new UserCouponReservationResult(userCouponId, UserCouponStatus.RESERVED,
            new BigDecimal("3000"), reservedAt));

    mockMvc.perform(post(PATH, userCouponId)
            .contentType("application/json")
            .content(body()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.userCouponId").value(userCouponId.toString()))
        .andExpect(jsonPath("$.data.status").value("RESERVED"))
        .andExpect(jsonPath("$.data.discountAmount").value(3000))
        .andExpect(jsonPath("$.data.reservedAt").value("2026-12-20T12:00:00"));
  }

  @Test
  void 다른_주문이_예약_중이면_409를_반환한다() throws Exception {
    given(userCouponUsageService.reserve(any(), any(), any(), any(), any(), any()))
        .willThrow(new BusinessException(CouponUsageErrorCode.USER_COUPON_RESERVED_BY_OTHER_ORDER));

    mockMvc.perform(post(PATH, UUID.randomUUID())
            .contentType("application/json")
            .content(body()))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("COUPON4094"));
  }

  @Test
  void 주문_금액이_없으면_400을_반환한다() throws Exception {
    String withoutAmount = """
        {
          "orderId": "%s",
          "userId": "%s",
          "shopId": "%s"
        }
        """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

    mockMvc.perform(post(PATH, UUID.randomUUID())
            .contentType("application/json")
            .content(withoutAmount))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  private static String body() {
    return BODY.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
  }
}
