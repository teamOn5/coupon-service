package com.teamon5.livepick.shopcoupon.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ClaimableShopCouponResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "Shop Coupon", description = "구매자 쇼핑몰 쿠폰 API")
public interface ShopCouponControllerDocs {

  @Operation(summary = "받을 수 있는 쿠폰 목록 조회",
      description = "쇼핑몰에서 발급 중인 일반(GENERAL) 쿠폰을 최신순으로 조회한다. 라이브 쿠폰은 제외한다."
          + " 비로그인도 조회할 수 있고, X-User-Id가 있으면 이미 받은 쿠폰에 isClaimed=true를 준다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "쇼핑몰 ID 또는 X-User-Id 형식 오류 (COMMON4001)")
  })
  ResponseEntity<ApiResponse<List<ClaimableShopCouponResponse>>> getClaimableShopCoupons(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @Parameter(description = "로그인 사용자 ID (UUID). 없으면 비로그인") UUID userId);
}
