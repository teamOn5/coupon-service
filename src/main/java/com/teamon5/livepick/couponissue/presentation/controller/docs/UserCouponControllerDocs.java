package com.teamon5.livepick.couponissue.presentation.controller.docs;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponSearchRequest;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "User Coupon", description = "구매자 쿠폰함 API")
public interface UserCouponControllerDocs {

  @Operation(summary = "내가 받은 쿠폰 목록 조회",
      description = "받은 쿠폰을 최근 발급순으로 조회한다. status 기본값은 ISSUED이고, 주문 진행 중(RESERVED)과"
          + " 기간이 지난 쿠폰은 ISSUED 목록에서 제외한다. 기간이 지난 쿠폰은 EXPIRED로 조회된다."
          + " orderAmount를 주면 usable과 expectedDiscountAmount를 계산하고, 없으면 null이다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "조회 조건 오류 (COMMON4000) 또는 X-User-Id·shopId 형식 오류 (COMMON4001)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "X-User-Id 없음 (COMMON4010)")
  })
  ResponseEntity<ApiResponse<PageResult<UserCouponSummaryResponse>>> getMyCoupons(
      @Parameter(description = "로그인 사용자 ID (UUID)") UUID userId,
      @ParameterObject UserCouponSearchRequest request);
}
