package com.teamon5.livepick.coupon.presentation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponSearchCondition;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;
import com.teamon5.livepick.coupon.application.service.CouponCommandService;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TestCouponController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class TestCouponControllerTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CouponQueryService couponQueryService;

  @MockitoBean
  private CouponCommandService couponCommandService;

  @Test
  void 쿠폰_목록_조회에_성공하면_200과_페이지를_반환한다() throws Exception {
    UUID first = UUID.randomUUID();
    UUID second = UUID.randomUUID();
    CouponSearchCondition condition = new CouponSearchCondition(List.of(first, second),
        DiscountType.FIXED, "정액", 1, 10);
    given(couponQueryService.getCoupons(condition)).willReturn(PageResult.of(
        List.of(fixedCoupon(first)), 1, 10, 11));

    mockMvc.perform(get("/api/v1/test/coupons")
            .param("couponIds", first + "," + second)
            .param("discountType", "FIXED")
            .param("keyword", "정액")
            .param("page", "1")
            .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content[0].couponId").value(first.toString()))
        .andExpect(jsonPath("$.data.content[0].couponName").value("정액 쿠폰"))
        .andExpect(jsonPath("$.data.content[0].discountAmount").value(3000.00))
        .andExpect(jsonPath("$.data.content[0].updatedAt").doesNotExist())
        .andExpect(jsonPath("$.data.page").value(1))
        .andExpect(jsonPath("$.data.size").value(10))
        .andExpect(jsonPath("$.data.totalElements").value(11));
  }

  @Test
  void 조회_조건이_없으면_기본_페이지로_조회한다() throws Exception {
    given(couponQueryService.getCoupons(new CouponSearchCondition(null, null, null, 0, 20)))
        .willReturn(PageResult.of(List.of(), 0, 20, 0));

    mockMvc.perform(get("/api/v1/test/coupons"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.page").value(0))
        .andExpect(jsonPath("$.data.size").value(20))
        .andExpect(jsonPath("$.data.totalElements").value(0));
  }

  @Test
  void 쿠폰_ID가_100개를_넘으면_400을_반환한다() throws Exception {
    String couponIds = IntStream.range(0, 101)
        .mapToObj(i -> UUID.randomUUID().toString())
        .collect(Collectors.joining(","));

    mockMvc.perform(get("/api/v1/test/coupons").param("couponIds", couponIds))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "11111111-1111-1111-1111-111111111101,",
      "11111111-1111-1111-1111-111111111101,,11111111-1111-1111-1111-111111111102",
      ","
  })
  void 쿠폰_ID_목록에_빈_값이_있으면_400을_반환한다(String couponIds) throws Exception {
    mockMvc.perform(get("/api/v1/test/coupons").param("couponIds", couponIds))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @ParameterizedTest
  @CsvSource({
      "couponIds, not-a-uuid",
      "discountType, UNKNOWN",
      "page, -1",
      "size, 0",
      "size, 101"
  })
  void 조회_조건이_잘못되면_400을_반환한다(String name, String value) throws Exception {
    mockMvc.perform(get("/api/v1/test/coupons").param(name, value))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

  @Test
  void 쿠폰_상세_조회에_성공하면_200과_쿠폰_정보를_반환한다() throws Exception {
    UUID couponId = UUID.randomUUID();
    given(couponQueryService.getCoupon(couponId)).willReturn(new CouponResult(couponId,
        "겨울 니트 20% 할인", "니트 전 상품", DiscountType.PERCENT, null, new BigDecimal("20.00"),
        new BigDecimal("5000.00"), new BigDecimal("30000.00"), NOW, NOW));

    mockMvc.perform(get("/api/v1/test/coupons/{couponId}", couponId))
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

    mockMvc.perform(get("/api/v1/test/coupons/{couponId}", couponId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("COUPON4040"));
  }

  @Test
  void 쿠폰_ID가_UUID_형식이_아니면_400을_반환한다() throws Exception {
    mockMvc.perform(get("/api/v1/test/coupons/{couponId}", "not-a-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4001"));
  }

  @Test
  void 쿠폰_생성에_성공하면_201과_쿠폰_정보를_반환한다() throws Exception {
    UUID couponId = UUID.randomUUID();
    given(couponCommandService.createCoupon(any(CouponCreateCommand.class))).willReturn(
        new CouponResult(couponId, "겨울 니트 20% 할인", "니트 전 상품", DiscountType.PERCENT, null,
            new BigDecimal("20.00"), new BigDecimal("5000.00"), new BigDecimal("30000.00"), NOW,
            NOW));

    mockMvc.perform(post("/api/v1/test/coupons").contentType(MediaType.APPLICATION_JSON).content("""
            {
              "couponName": "겨울 니트 20% 할인",
              "couponDescription": "니트 전 상품",
              "discountType": "PERCENT",
              "discountRate": 20,
              "maxDiscountAmount": 5000,
              "minimumOrderAmount": 30000
            }
            """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.couponId").value(couponId.toString()))
        .andExpect(jsonPath("$.data.couponName").value("겨울 니트 20% 할인"))
        .andExpect(jsonPath("$.data.discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data.discountAmount").isEmpty())
        .andExpect(jsonPath("$.data.discountRate").value(20.00));
  }

  @Test
  void 최소_주문_금액을_보내지_않으면_값_없이_서비스에_전달한다() throws Exception {
    given(couponCommandService.createCoupon(any(CouponCreateCommand.class))).willReturn(
        new CouponResult(UUID.randomUUID(), "정액 쿠폰", null, DiscountType.FIXED,
            new BigDecimal("3000.00"), null, null, new BigDecimal("0.00"), NOW, NOW));

    mockMvc.perform(post("/api/v1/test/coupons").contentType(MediaType.APPLICATION_JSON).content("""
            {"couponName": "정액 쿠폰", "discountType": "FIXED", "discountAmount": 3000}
            """))
        .andExpect(status().isCreated());

    ArgumentCaptor<CouponCreateCommand> captor =
        ArgumentCaptor.forClass(CouponCreateCommand.class);
    verify(couponCommandService).createCoupon(captor.capture());
    assertThat(captor.getValue().minimumOrderAmount()).isNull();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "{\"discountType\": \"FIXED\", \"discountAmount\": 3000}",
      "{\"couponName\": \" \", \"discountType\": \"FIXED\", \"discountAmount\": 3000}",
      "{\"couponName\": \"정액 쿠폰\", \"discountAmount\": 3000}",
      "{\"couponName\": \"정액 쿠폰\", \"discountType\": \"FIXED\", \"discountAmount\": 0}",
      "{\"couponName\": \"정률 쿠폰\", \"discountType\": \"PERCENT\", \"discountRate\": 100.01}",
      "{\"couponName\": \"정률 쿠폰\", \"discountType\": \"PERCENT\", \"discountRate\": 0}",
      "{\"couponName\": \"정액 쿠폰\", \"discountType\": \"FIXED\", \"discountAmount\": 3000,"
          + " \"minimumOrderAmount\": -1}",
      "{\"couponName\": \"정액 쿠폰\", \"discountType\": \"FIXED\","
          + " \"discountAmount\": 99999999999999999999}",
      "{\"couponName\": \"정액 쿠폰\", \"discountType\": \"FIXED\", \"discountAmount\": 0.001}",
      "{\"couponName\": \"정률 쿠폰\", \"discountType\": \"PERCENT\", \"discountRate\": 10.001}",
      "{\"couponName\": \"정률 쿠폰\", \"discountType\": \"PERCENT\", \"discountRate\": 10,"
          + " \"maxDiscountAmount\": 10000000000}",
      "{\"couponName\": \"정액 쿠폰\", \"discountType\": \"FIXED\", \"discountAmount\": 3000,"
          + " \"minimumOrderAmount\": 0.001}"
  })
  void 요청_값이_검증에_실패하면_400을_반환한다(String body) throws Exception {
    mockMvc.perform(post("/api/v1/test/coupons").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest());

    verify(couponCommandService, never()).createCoupon(any(CouponCreateCommand.class));
  }

  @Test
  void 쿠폰명이_100자를_넘으면_400을_반환한다() throws Exception {
    String body = "{\"couponName\": \"" + "가".repeat(101)
        + "\", \"discountType\": \"FIXED\", \"discountAmount\": 3000}";

    mockMvc.perform(post("/api/v1/test/coupons").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest());

    verify(couponCommandService, never()).createCoupon(any(CouponCreateCommand.class));
  }

  @Test
  void 할인_방식과_맞지_않는_할인_정보면_400과_COUPON4002를_반환한다() throws Exception {
    given(couponCommandService.createCoupon(any(CouponCreateCommand.class)))
        .willThrow(new BusinessException(CouponErrorCode.INVALID_COUPON_DISCOUNT));

    mockMvc.perform(post("/api/v1/test/coupons").contentType(MediaType.APPLICATION_JSON).content("""
            {"couponName": "정액 쿠폰", "discountType": "FIXED", "discountAmount": 3000,
             "discountRate": 10}
            """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COUPON4002"));
  }

  @Test
  void 쿠폰_수정에_성공하면_200과_수정된_쿠폰_정보를_반환한다() throws Exception {
    UUID couponId = UUID.randomUUID();
    given(couponCommandService.updateCoupon(new CouponUpdateCommand(couponId,
        "겨울 니트 30% 할인", null, DiscountType.PERCENT, null, new BigDecimal("30"),
        new BigDecimal("10000"), new BigDecimal("50000"))))
        .willReturn(new CouponResult(couponId, "겨울 니트 30% 할인", "니트 전 상품",
            DiscountType.PERCENT, null, new BigDecimal("30.00"), new BigDecimal("10000.00"),
            new BigDecimal("50000.00"), NOW, NOW));

    mockMvc.perform(patch("/api/v1/test/coupons/{couponId}", couponId)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"couponName": "겨울 니트 30% 할인", "discountType": "PERCENT",
                 "discountRate": 30, "maxDiscountAmount": 10000, "minimumOrderAmount": 50000}
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("COMMON2000"))
        .andExpect(jsonPath("$.data.couponId").value(couponId.toString()))
        .andExpect(jsonPath("$.data.couponName").value("겨울 니트 30% 할인"))
        .andExpect(jsonPath("$.data.discountType").value("PERCENT"))
        .andExpect(jsonPath("$.data.discountRate").value(30.00))
        .andExpect(jsonPath("$.data.minimumOrderAmount").value(50000.00));
  }

  @Test
  void 정의되지_않은_필드를_보내면_400과_COMMON4003을_반환하고_수정하지_않는다() throws Exception {
    mockMvc.perform(patch("/api/v1/test/coupons/{couponId}", UUID.randomUUID())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"couponName\": \"새 이름\", \"discountPercent\": 30}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4003"));

    verifyNoInteractions(couponCommandService);
  }

  @Test
  void 쿠폰명이_100자를_넘으면_400과_COMMON4000을_반환한다() throws Exception {
    mockMvc.perform(patch("/api/v1/test/coupons/{couponId}", UUID.randomUUID())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"couponName\": \"" + "가".repeat(101) + "\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));

    verifyNoInteractions(couponCommandService);
  }

  @Test
  void 수정할_쿠폰이_없으면_404와_COUPON4040을_반환한다() throws Exception {
    UUID couponId = UUID.randomUUID();
    given(couponCommandService.updateCoupon(new CouponUpdateCommand(couponId, "새 이름", null,
        null, null, null, null, null)))
        .willThrow(new BusinessException(CouponErrorCode.COUPON_NOT_FOUND));

    mockMvc.perform(patch("/api/v1/test/coupons/{couponId}", couponId)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"couponName\": \"새 이름\"}"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("COUPON4040"));
  }

  private CouponResult fixedCoupon(UUID couponId) {
    return new CouponResult(couponId, "정액 쿠폰", null, DiscountType.FIXED,
        new BigDecimal("3000.00"), null, null, BigDecimal.ZERO, NOW, NOW);
  }
}
