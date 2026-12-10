package com.teamon5.livepick.couponissue.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.couponissue.application.service.UserCouponQueryService;
import com.teamon5.livepick.couponissue.presentation.controller.docs.UserCouponControllerDocs;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponSearchRequest;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponSummaryResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/coupons/me")
@RequiredArgsConstructor
public class UserCouponController implements UserCouponControllerDocs {

  private final UserCouponQueryService userCouponQueryService;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<PageResult<UserCouponSummaryResponse>>> getMyCoupons(
      @CurrentUser(required = false) AuthUser user,
      @Valid @ModelAttribute UserCouponSearchRequest request) {
    UUID userId = user == null ? null : user.accountId();
    return ApiResponses.ok(userCouponQueryService.getMyCoupons(request.toCondition(userId))
        .map(UserCouponSummaryResponse::from));
  }
}
