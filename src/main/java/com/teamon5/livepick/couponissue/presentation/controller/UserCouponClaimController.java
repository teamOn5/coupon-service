package com.teamon5.livepick.couponissue.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.couponissue.application.facade.UserCouponClaimFacade;
import com.teamon5.livepick.couponissue.presentation.controller.docs.UserCouponClaimControllerDocs;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponClaimResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/shop-coupons/{shopCouponId}/claims")
@RequiredArgsConstructor
public class UserCouponClaimController implements UserCouponClaimControllerDocs {

  private final UserCouponClaimFacade userCouponClaimFacade;

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<UserCouponClaimResponse>> claimGeneralCoupon(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @PathVariable UUID shopCouponId) {
    return ApiResponses.created(UserCouponClaimResponse.from(
        userCouponClaimFacade.claimGeneralCoupon(userId, shopCouponId)));
  }
}
