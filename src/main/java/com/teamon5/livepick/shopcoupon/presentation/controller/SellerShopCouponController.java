package com.teamon5.livepick.shopcoupon.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.auth.RequireRole;
import com.msa.common.core.page.PageResult;
import com.msa.common.core.type.UserRole;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shopcoupon.application.facade.SellerShopCouponFacade;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import com.teamon5.livepick.shopcoupon.presentation.controller.docs.SellerShopCouponControllerDocs;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponCreateRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponDetailResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSearchRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSummaryResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponUpdateRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/seller/coupons/shops/{shopId}")
@RequireRole(UserRole.SELLER)
@RequiredArgsConstructor
public class SellerShopCouponController implements SellerShopCouponControllerDocs {

  private final ShopCouponQueryService shopCouponQueryService;
  private final SellerShopCouponFacade sellerShopCouponFacade;

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<ShopCouponDetailResponse>> createShopCoupon(
      @PathVariable UUID shopId,
      @CurrentUser AuthUser user,
      @Valid @RequestBody ShopCouponCreateRequest request) {
    return ApiResponses.created(ShopCouponDetailResponse.from(
        sellerShopCouponFacade.createShopCoupon(user.accountId(), request.toCommand(shopId))));
  }

  @Override
  @PatchMapping("/{shopCouponId}")
  public ResponseEntity<ApiResponse<ShopCouponDetailResponse>> updateShopCouponDetails(
      @PathVariable UUID shopId,
      @PathVariable UUID shopCouponId,
      @CurrentUser AuthUser user,
      @Valid @RequestBody ShopCouponUpdateRequest request) {
    return ApiResponses.ok(ShopCouponDetailResponse.from(
        sellerShopCouponFacade.updateShopCoupon(user.accountId(), shopId, shopCouponId,
            request.toCommand())));
  }

  @Override
  @DeleteMapping("/{shopCouponId}")
  public ResponseEntity<ApiResponse<Void>> deleteShopCoupon(
      @PathVariable UUID shopId,
      @PathVariable UUID shopCouponId,
      @CurrentUser AuthUser user) {
    sellerShopCouponFacade.deleteShopCoupon(user.accountId(), shopId, shopCouponId);
    return ApiResponses.ok();
  }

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
