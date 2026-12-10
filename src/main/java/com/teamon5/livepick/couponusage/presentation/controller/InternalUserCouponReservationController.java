package com.teamon5.livepick.couponusage.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.couponusage.application.service.UserCouponUsageService;
import com.teamon5.livepick.couponusage.presentation.controller.docs.InternalUserCouponReservationControllerDocs;
import com.teamon5.livepick.couponusage.presentation.dto.UserCouponReservationRequest;
import com.teamon5.livepick.couponusage.presentation.dto.UserCouponReservationResponse;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/user-coupons")
@RequiredArgsConstructor
public class InternalUserCouponReservationController
    implements InternalUserCouponReservationControllerDocs {

  private final UserCouponUsageService userCouponUsageService;

  @Override
  @PostMapping("/{userCouponId}/reservations")
  public ResponseEntity<ApiResponse<UserCouponReservationResponse>> reserve(
      @PathVariable UUID userCouponId,
      @Valid @RequestBody UserCouponReservationRequest request) {
    return ApiResponses.ok(UserCouponReservationResponse.from(userCouponUsageService.reserve(
        userCouponId, request.userId(), request.shopId(), request.orderId(),
        request.orderAmount(), LocalDateTime.now())));
  }
}
