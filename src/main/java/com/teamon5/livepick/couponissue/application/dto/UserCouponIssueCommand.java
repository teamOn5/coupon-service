package com.teamon5.livepick.couponissue.application.dto;

import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import java.util.UUID;

public record UserCouponIssueCommand(
    UUID requestId,
    UUID shopCouponUuid,
    UUID userId,
    IssueSource source,
    UUID liveId) {
}
