package com.teamon5.livepick.shopcoupon.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.InternalShopCouponDetailResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "Internal Shop Coupon", description = "서비스 간 쇼핑몰 쿠폰 API")
public interface InternalShopCouponControllerDocs {

  @Operation(summary = "쿠폰 상세 조회 (내부)",
      description = "다른 서비스가 쓰는 발행 상세 조회. 쇼핑몰, 타입, 기간, 공개 조건 판단은 호출한 서비스가 한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "발행 ID 형식 오류 (COMMON4001)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "발행 없음, 삭제된 발행 포함 (COUPON4041)")
  })
  ResponseEntity<ApiResponse<InternalShopCouponDetailResponse>> getShopCoupon(
      @Parameter(description = "발행 ID (UUID)", required = true) UUID shopCouponId);
}
