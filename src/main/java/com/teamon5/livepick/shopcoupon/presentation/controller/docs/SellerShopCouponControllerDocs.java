package com.teamon5.livepick.shopcoupon.presentation.controller.docs;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponDetailResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSearchRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "Seller Shop Coupon", description = "판매자 쇼핑몰 쿠폰 API")
public interface SellerShopCouponControllerDocs {

  @Operation(summary = "내 쿠폰 목록 조회",
      description = "쇼핑몰에 발행한 쿠폰을 최신순으로 조회한다. 삭제된 발행은 제외한다."
          + " 쿠폰 타입(GENERAL, LIVE)과 상태(SCHEDULED, ISSUING, ENDED, INACTIVE)로 거를 수 있다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "쇼핑몰 ID 형식 오류 (COMMON4001), 잘못된 조회 조건 (COMMON4000)")
  })
  ResponseEntity<ApiResponse<PageResult<ShopCouponSummaryResponse>>> getShopCoupons(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @ParameterObject ShopCouponSearchRequest request);

  @Operation(summary = "쇼핑몰 쿠폰 상세 조회",
      description = "쇼핑몰에 발행한 쿠폰의 할인 규칙, 발행 조건, 현재 발급 수량과 상태를 조회한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "쇼핑몰 ID 또는 발행 ID 형식 오류 (COMMON4001)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "다른 쇼핑몰의 발행 (COUPON4030)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "발행 없음, 삭제된 발행 포함 (COUPON4041)")
  })
  ResponseEntity<ApiResponse<ShopCouponDetailResponse>> getShopCoupon(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @Parameter(description = "발행 ID (UUID)", required = true) UUID shopCouponId);
}
