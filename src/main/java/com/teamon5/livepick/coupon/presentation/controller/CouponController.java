package com.teamon5.livepick.coupon.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.presentation.controller.docs.CouponControllerDocs;
import com.teamon5.livepick.coupon.presentation.dto.CouponDetailResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController implements CouponControllerDocs {

  private final CouponQueryService couponQueryService;

  @Override
  @GetMapping("/{couponId}")
  public ResponseEntity<ApiResponse<CouponDetailResponse>> getCoupon(
      @PathVariable UUID couponId) {
    return ApiResponses.ok(CouponDetailResponse.from(couponQueryService.getCoupon(couponId)));
  }
}
