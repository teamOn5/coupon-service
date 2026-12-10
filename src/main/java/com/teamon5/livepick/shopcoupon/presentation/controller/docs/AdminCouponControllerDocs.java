package com.teamon5.livepick.shopcoupon.presentation.controller.docs;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.AdminShopCouponSearchRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.AdminShopCouponSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "Admin Coupon", description = "관리자 쿠폰 API")
public interface AdminCouponControllerDocs {

  @Operation(summary = "전체 쿠폰 목록 조회",
      description = "모든 쇼핑몰의 발행 목록을 최신순으로 조회한다. 쇼핑몰, 쿠폰 타입, 상태, 쿠폰명으로 거를 수 있다."
          + " 삭제된 발행은 includeDeleted가 true일 때만 포함한다. 관리자 권한이 필요하다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "잘못된 조회 조건 (쇼핑몰 ID 형식 포함)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "X-Account-Id 없음 또는 형식 오류 (COMMON4010)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "관리자가 아님 (COMMON4030)")
  })
  ResponseEntity<ApiResponse<PageResult<AdminShopCouponSummaryResponse>>> getShopCoupons(
      @ParameterObject AdminShopCouponSearchRequest request);
}
