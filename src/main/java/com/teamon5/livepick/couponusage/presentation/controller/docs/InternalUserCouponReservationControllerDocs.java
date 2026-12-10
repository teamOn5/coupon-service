package com.teamon5.livepick.couponusage.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.couponusage.presentation.dto.UserCouponReservationRequest;
import com.teamon5.livepick.couponusage.presentation.dto.UserCouponReservationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "Internal User Coupon Usage", description = "서비스 간 사용자 쿠폰 사용 API")
public interface InternalUserCouponReservationControllerDocs {

  @Operation(summary = "쿠폰 사용 예약 (내부)",
      description = "주문 생성 때 호출한다. 쿠폰을 예약(ISSUED → RESERVED)하고 할인액을 돌려준다."
          + " 같은 주문 ID로 다시 오면 처음 결과를 돌려준다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "예약 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "요청 형식 오류(COMMON4000), 최소 주문 금액 미달(COUPON40019),"
              + " 다른 쇼핑몰 쿠폰(COUPON40017), 만료(COUPON40018)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "쿠폰 주인이 아님 (COUPON4031)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "쿠폰 없음 (COUPON4042)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
          description = "이미 사용됨 (COUPON4093), 다른 주문에서 예약 중 (COUPON4094)")
  })
  ResponseEntity<ApiResponse<UserCouponReservationResponse>> reserve(
      @Parameter(description = "사용자 쿠폰 ID (UUID)", required = true) UUID userCouponId,
      UserCouponReservationRequest request);
}
