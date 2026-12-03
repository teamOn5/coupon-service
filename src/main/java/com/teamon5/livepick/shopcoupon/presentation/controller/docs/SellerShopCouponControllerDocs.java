package com.teamon5.livepick.shopcoupon.presentation.controller.docs;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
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
}
