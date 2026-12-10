package com.teamon5.livepick.couponissue.presentation.dto;

import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueCommand;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UserCouponIssueRequest(
    @NotNull UUID requestId,
    @NotNull UUID userId,
    @NotNull IssueSource source,
    UUID liveId) {

  public UserCouponIssueCommand toCommand(UUID shopCouponId) {
    return new UserCouponIssueCommand(requestId, shopCouponId, userId, source, liveId);
  }
}
