package com.teamon5.livepick.couponissue.presentation.controller.docs;

import com.msa.common.auth.AuthUser;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponClaimResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "User Coupon", description = "구매자 쿠폰함 API")
public interface UserCouponClaimControllerDocs {

  @Operation(summary = "유저 쿠폰 받기",
      description = "GENERAL 쿠폰을 받는다. LIVE 쿠폰은 라이브 공개 조건을 건너뛰지 않도록 이 API로 받을 수 없다."
          + " 발급 기간이 아니거나 비활성·삭제된 쿠폰도 받을 수 없다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
          description = "받기 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "라이브 쿠폰 (COUPON40012) 또는 발급 기간 아님·비활성 (COUPON40013)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "X-Account-Id 없음 또는 형식 오류 (COMMON4010)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "쿠폰 없음 (COUPON4041)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
          description = "인당 제한 초과 (COUPON4090) 또는 수량 소진 (COUPON4091)")
  })
  ResponseEntity<ApiResponse<UserCouponClaimResponse>> claimGeneralCoupon(
      @Parameter(hidden = true) AuthUser user,
      @Parameter(description = "쇼핑몰 쿠폰 ID (UUID)") UUID shopCouponId);
}
