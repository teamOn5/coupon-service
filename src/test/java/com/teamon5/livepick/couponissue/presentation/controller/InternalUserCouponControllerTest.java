package com.teamon5.livepick.couponissue.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.error.BusinessException;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueResult;
import com.teamon5.livepick.couponissue.application.facade.UserCouponIssueFacade;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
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

@WebMvcTest(InternalUserCouponController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class InternalUserCouponControllerTest {

  private static final UUID REQUEST_ID = UUID.randomUUID();
  private static final UUID SHOP_COUPON_ID = UUID.randomUUID();
  private static final UUID USER_ID = UUID.randomUUID();
  private static final String PATH = "/internal/v1/shop-coupons/" + SHOP_COUPON_ID + "/claims";
  private static final String BODY = """
      {
        "requestId": "%s",
        "userId": "%s",
        "source": "SYSTEM"
      }
      """.formatted(REQUEST_ID, USER_ID);

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private UserCouponIssueFacade userCouponIssueFacade;

  @Test
  void 처음_발급하면_201과_발급된_쿠폰_정보를_반환한다() throws Exception {
    UserCoupon userCoupon = userCoupon();
    given(userCouponIssueFacade.issue(any()))
        .willReturn(UserCouponIssueResult.first(userCoupon, SHOP_COUPON_ID));

    mockMvc.perform(post(PATH).contentType("application/json").content(BODY))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.userCouponId").value(userCoupon.getUserCouponUuid().toString()))
        .andExpect(jsonPath("$.data.shopCouponId").value(SHOP_COUPON_ID.toString()))
        .andExpect(jsonPath("$.data.couponName").value("내부 발급 3,000원"))
        .andExpect(jsonPath("$.data.discountType").value("FIXED"))
        .andExpect(jsonPath("$.data.discountAmount").value(3000))
        .andExpect(jsonPath("$.data.status").value("ISSUED"))
        .andExpect(jsonPath("$.data.source").value("SYSTEM"));
  }

  @Test
  void 같은_requestId로_다시_요청하면_200과_처음_발급_결과를_반환한다() throws Exception {
    given(userCouponIssueFacade.issue(any()))
        .willReturn(UserCouponIssueResult.replay(userCoupon(), SHOP_COUPON_ID));

    mockMvc.perform(post(PATH).contentType("application/json").content(BODY))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.shopCouponId").value(SHOP_COUPON_ID.toString()));
  }

  @Test
  void 발급_기간이_아니면_400과_COUPON40013을_반환한다() throws Exception {
    given(userCouponIssueFacade.issue(any()))
        .willThrow(new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_CLAIMABLE));

    mockMvc.perform(post(PATH).contentType("application/json").content(BODY))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COUPON40013"));
  }

  @Test
  void 필수값이_없으면_400을_반환한다() throws Exception {
    String bodyWithoutUserId = """
        {
          "requestId": "%s",
          "source": "SYSTEM"
        }
        """.formatted(REQUEST_ID);

    mockMvc.perform(post(PATH).contentType("application/json").content(bodyWithoutUserId))
        .andExpect(status().isBadRequest());
  }

  private UserCoupon userCoupon() {
    CouponSnapshot snapshot = new CouponSnapshot("내부 발급 3,000원", null, DiscountType.FIXED,
        new BigDecimal("3000"), null, null, new BigDecimal("30000"));
    LocalDateTime issuedAt = LocalDateTime.of(2026, 12, 20, 11, 20);
    return UserCoupon.create(1L, USER_ID, UUID.randomUUID(), snapshot, IssueSource.SYSTEM, null,
        REQUEST_ID, issuedAt, LocalDateTime.of(2026, 12, 31, 23, 59));
  }
}
