package com.teamon5.livepick.shopcoupon.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import com.teamon5.livepick.shopcoupon.presentation.controller.docs.InternalShopCouponControllerDocs;
import com.teamon5.livepick.shopcoupon.presentation.dto.InternalShopCouponDetailResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/coupons/shops")
@RequiredArgsConstructor
public class InternalShopCouponController implements InternalShopCouponControllerDocs {

  private final ShopCouponQueryService shopCouponQueryService;

  @Override
  @GetMapping("/{shopCouponId}")
  public ResponseEntity<ApiResponse<InternalShopCouponDetailResponse>> getShopCoupon(
      @PathVariable UUID shopCouponId) {
    return ApiResponses.ok(InternalShopCouponDetailResponse.from(
        shopCouponQueryService.getShopCoupon(shopCouponId)));
  }
}
