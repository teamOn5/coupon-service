package com.teamon5.livepick.coupon.presentation.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponSearchCondition;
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
  void 쿠폰_목록_조회에_성공하면_200과_페이지를_반환한다() throws Exception {
    UUID first = UUID.randomUUID();
    UUID second = UUID.randomUUID();
    CouponSearchCondition condition = new CouponSearchCondition(List.of(first, second),
        DiscountType.FIXED, "정액", 1, 10);
    given(couponQueryService.getCoupons(condition)).willReturn(PageResult.of(
        List.of(fixedCoupon(first)), 1, 10, 11));

    mockMvc.perform(get("/api/v1/coupons")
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

    mockMvc.perform(get("/api/v1/coupons"))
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

    mockMvc.perform(get("/api/v1/coupons").param("couponIds", couponIds))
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
    mockMvc.perform(get("/api/v1/coupons").param("couponIds", couponIds))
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
    mockMvc.perform(get("/api/v1/coupons").param(name, value))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("COMMON4000"));
  }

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

  private CouponResult fixedCoupon(UUID couponId) {
    return new CouponResult(couponId, "정액 쿠폰", null, DiscountType.FIXED,
        new BigDecimal("3000.00"), null, null, BigDecimal.ZERO, NOW, NOW);
  }
}
