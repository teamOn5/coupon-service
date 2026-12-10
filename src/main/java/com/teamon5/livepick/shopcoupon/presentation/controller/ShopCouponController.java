package com.teamon5.livepick.shopcoupon.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import com.teamon5.livepick.shopcoupon.presentation.controller.docs.ShopCouponControllerDocs;
import com.teamon5.livepick.shopcoupon.presentation.dto.ClaimableShopCouponResponse;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/coupons/shops/{shopId}")
@RequiredArgsConstructor
public class ShopCouponController implements ShopCouponControllerDocs {

  private final ShopCouponQueryService shopCouponQueryService;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<List<ClaimableShopCouponResponse>>> getClaimableShopCoupons(
      @PathVariable UUID shopId,
      @CurrentUser(required = false) AuthUser user) {
    UUID userId = user == null ? null : user.accountId();
    return ApiResponses.ok(shopCouponQueryService.getClaimableShopCoupons(shopId, userId).stream()
        .map(ClaimableShopCouponResponse::from)
        .toList());
  }
}
