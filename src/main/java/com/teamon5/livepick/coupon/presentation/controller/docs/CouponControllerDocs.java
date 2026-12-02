package com.teamon5.livepick.coupon.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.coupon.presentation.dto.CouponDetailResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "Coupon", description = "공통 쿠폰 API")
public interface CouponControllerDocs {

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
}
