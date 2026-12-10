package com.teamon5.livepick.couponissue.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponIssueRequest;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponIssueResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "Internal User Coupon", description = "서버 간 쿠폰 발급 API")
public interface InternalUserCouponControllerDocs {

  @Operation(summary = "쿠폰 발급 (내부)",
      description = "다른 서비스가 사용자에게 쿠폰을 발급한다. 발급 자격(라이브 공개 여부)은 호출한 쪽이 확인한다."
          + " 같은 requestId로 다시 요청하면 처음 발급 결과를 200으로 돌려준다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
          description = "발급 성공 (처음 발급)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "같은 requestId로 이미 발급됨. 처음 발급 결과를 그대로 돌려줌"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "발급 기간 아님·비활성·삭제 (COUPON40013), 발급 경로와 라이브 정보·쿠폰 종류 불일치 (COUPON40016)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "발행 쿠폰 없음 (COUPON4041)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
          description = "인당 제한 초과 (COUPON4090) 또는 수량 소진 (COUPON4091)")
  })
  ResponseEntity<ApiResponse<UserCouponIssueResponse>> issueUserCoupon(
      @Parameter(description = "쇼핑몰 쿠폰 ID (UUID)") UUID shopCouponId,
      UserCouponIssueRequest request);
}
