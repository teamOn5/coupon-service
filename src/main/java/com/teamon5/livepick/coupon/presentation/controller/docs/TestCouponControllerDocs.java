package com.teamon5.livepick.coupon.presentation.controller.docs;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.coupon.presentation.dto.CouponCreateRequest;
import com.teamon5.livepick.coupon.presentation.dto.CouponDetailResponse;
import com.teamon5.livepick.coupon.presentation.dto.CouponSearchRequest;
import com.teamon5.livepick.coupon.presentation.dto.CouponSummaryResponse;
import com.teamon5.livepick.coupon.presentation.dto.CouponUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "Test Coupon", description = "공통 쿠폰 테스트 API. 쿠폰 CRUD는 서비스 내부에서만 쓰며, 이 API는 동작 확인용이다.")
public interface TestCouponControllerDocs {

  @Operation(summary = "쿠폰 목록 조회",
      description = "쿠폰 ID 목록(쉼표 구분, 최대 100개), 할인 방식, 쿠폰명 키워드로 공통 쿠폰을 최신순으로 조회한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "잘못된 조회 조건 (COMMON4000)")
  })
  ResponseEntity<ApiResponse<PageResult<CouponSummaryResponse>>> getCoupons(
      @ParameterObject CouponSearchRequest request);

  @Operation(summary = "쿠폰 생성",
      description = "공통 쿠폰(할인 규칙)을 생성한다. 소유와 발급 조건은 쿠폰을 연결하는 쪽에서 설정한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
          description = "생성 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "입력값 검증 실패, 할인 방식과 맞지 않는 할인 정보 (COUPON4002)")
  })
  ResponseEntity<ApiResponse<CouponDetailResponse>> createCoupon(CouponCreateRequest request);

  @Operation(summary = "쿠폰 상세 조회", description = "쿠폰 ID(UUID)로 공통 쿠폰 1개를 조회한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "쿠폰 ID 형식 오류 (COMMON4001)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "쿠폰 없음 (COUPON4040)")
  })
  ResponseEntity<ApiResponse<CouponDetailResponse>> getCoupon(
      @Parameter(description = "쿠폰 ID (UUID)", required = true) UUID couponId);

  @Operation(summary = "쿠폰 수정",
      description = "보낸 필드만 수정하고 보내지 않은 필드는 유지한다. null로 보낸 필드도 보내지 않은"
          + " 것으로 보고 유지한다. 할인 조건을 바꿀 때는"
          + " discountType과 유형에 맞는 값(정액: discountAmount, 정률: discountRate와"
          + " 선택 maxDiscountAmount)을 함께 보내야 하며, 할인 조건 전체가 교체된다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "수정 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "쿠폰 ID 형식 오류 (COMMON4001), 입력값 오류 (COMMON4000, COUPON4000~"
              + "COUPON4003), 정의되지 않은 필드 전달 (COMMON4003)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "쿠폰 없음 (COUPON4040)")
  })
  ResponseEntity<ApiResponse<CouponDetailResponse>> updateCoupon(
      @Parameter(description = "쿠폰 ID (UUID)", required = true) UUID couponId,
      CouponUpdateRequest request);
}
