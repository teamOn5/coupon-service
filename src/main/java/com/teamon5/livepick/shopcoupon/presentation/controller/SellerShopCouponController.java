package com.teamon5.livepick.shopcoupon.presentation.controller;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import com.teamon5.livepick.shopcoupon.presentation.controller.docs.SellerShopCouponControllerDocs;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponDetailResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSearchRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSummaryResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/seller/shops/{shopId}/coupons")
@RequiredArgsConstructor
public class SellerShopCouponController implements SellerShopCouponControllerDocs {

  private final ShopCouponQueryService shopCouponQueryService;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<PageResult<ShopCouponSummaryResponse>>> getShopCoupons(
      @PathVariable UUID shopId, @Valid @ModelAttribute ShopCouponSearchRequest request) {
    return ApiResponses.ok(shopCouponQueryService.getShopCoupons(request.toCondition(shopId))
        .map(ShopCouponSummaryResponse::from));
  }

  @Override
  @GetMapping("/{shopCouponId}")
  public ResponseEntity<ApiResponse<ShopCouponDetailResponse>> getShopCoupon(
      @PathVariable UUID shopId, @PathVariable UUID shopCouponId) {
    return ApiResponses.ok(ShopCouponDetailResponse.from(
        shopCouponQueryService.getShopCoupon(shopId, shopCouponId)));
  }
}
