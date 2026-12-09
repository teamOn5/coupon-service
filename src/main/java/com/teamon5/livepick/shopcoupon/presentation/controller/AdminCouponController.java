package com.teamon5.livepick.shopcoupon.presentation.controller;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shopcoupon.application.facade.AdminShopCouponFacade;
import com.teamon5.livepick.shopcoupon.presentation.controller.docs.AdminCouponControllerDocs;
import com.teamon5.livepick.shopcoupon.presentation.dto.AdminShopCouponSearchRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.AdminShopCouponSummaryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/coupons")
@RequiredArgsConstructor
public class AdminCouponController implements AdminCouponControllerDocs {

  private final AdminShopCouponFacade adminShopCouponFacade;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<PageResult<AdminShopCouponSummaryResponse>>> getShopCoupons(
      @RequestHeader(value = "X-User-Role", required = false) String userRole,
      @Valid @ModelAttribute AdminShopCouponSearchRequest request) {
    return ApiResponses.ok(adminShopCouponFacade.getShopCoupons(userRole, request.toCondition())
        .map(AdminShopCouponSummaryResponse::from));
  }
}
