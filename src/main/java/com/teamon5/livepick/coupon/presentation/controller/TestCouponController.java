package com.teamon5.livepick.coupon.presentation.controller;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.coupon.application.service.CouponCommandService;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.presentation.controller.docs.TestCouponControllerDocs;
import com.teamon5.livepick.coupon.presentation.dto.CouponCreateRequest;
import com.teamon5.livepick.coupon.presentation.dto.CouponDetailResponse;
import com.teamon5.livepick.coupon.presentation.dto.CouponSearchRequest;
import com.teamon5.livepick.coupon.presentation.dto.CouponSummaryResponse;
import com.teamon5.livepick.coupon.presentation.dto.CouponUpdateRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test/coupons")
@RequiredArgsConstructor
public class TestCouponController implements TestCouponControllerDocs {

  private final CouponQueryService couponQueryService;
  private final CouponCommandService couponCommandService;

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<CouponDetailResponse>> createCoupon(
      @Valid @RequestBody CouponCreateRequest request) {
    return ApiResponses.created(
        CouponDetailResponse.from(couponCommandService.createCoupon(request.toCommand())));
  }

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<PageResult<CouponSummaryResponse>>> getCoupons(
      @Valid @ModelAttribute CouponSearchRequest request) {
    return ApiResponses.ok(
        couponQueryService.getCoupons(request.toCondition()).map(CouponSummaryResponse::from));
  }

  @Override
  @GetMapping("/{couponId}")
  public ResponseEntity<ApiResponse<CouponDetailResponse>> getCoupon(
      @PathVariable UUID couponId) {
    return ApiResponses.ok(CouponDetailResponse.from(couponQueryService.getCoupon(couponId)));
  }

  @Override
  @PatchMapping("/{couponId}")
  public ResponseEntity<ApiResponse<CouponDetailResponse>> updateCoupon(
      @PathVariable UUID couponId, @Valid @RequestBody CouponUpdateRequest request) {
    return ApiResponses.ok(CouponDetailResponse.from(
        couponCommandService.updateCoupon(request.toCommand(couponId))));
  }
}
