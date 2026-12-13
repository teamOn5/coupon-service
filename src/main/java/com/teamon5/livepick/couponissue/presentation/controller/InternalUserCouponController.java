package com.teamon5.livepick.couponissue.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueResult;
import com.teamon5.livepick.couponissue.application.facade.UserCouponIssueFacade;
import com.teamon5.livepick.couponissue.presentation.controller.docs.InternalUserCouponControllerDocs;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponIssueRequest;
import com.teamon5.livepick.couponissue.presentation.dto.UserCouponIssueResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/shop-coupons/{shopCouponId}/claims")
@RequiredArgsConstructor
public class InternalUserCouponController implements InternalUserCouponControllerDocs {

  private final UserCouponIssueFacade userCouponIssueFacade;

  @Override
  @PostMapping
  public ResponseEntity<UserCouponIssueResponse> issueUserCoupon(
      @PathVariable UUID shopCouponId,
      @Valid @RequestBody UserCouponIssueRequest request) {
    UserCouponIssueResult result = userCouponIssueFacade.issue(request.toCommand(shopCouponId));
    UserCouponIssueResponse response = UserCouponIssueResponse.from(result);
    return result.firstIssue() ? ResponseEntity.status(HttpStatus.CREATED).body(response)
        : ResponseEntity.ok(response);
  }
}
