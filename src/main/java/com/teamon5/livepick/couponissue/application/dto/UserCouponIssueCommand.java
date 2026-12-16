package com.teamon5.livepick.couponissue.application.dto;

import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public record UserCouponIssueCommand(
    UUID requestId,
    UUID shopCouponUuid,
    UUID userId,
    IssueSource source,
    UUID liveId) {

  // 같은 사용자가 같은 쿠폰을 다시 받으면 같은 요청 ID가 되어 이전 결과를 돌려준다.
  public static UserCouponIssueCommand claim(UUID userId, UUID shopCouponUuid) {
    UUID requestId = UUID.nameUUIDFromBytes(
        ("CLAIM:" + userId + ":" + shopCouponUuid).getBytes(StandardCharsets.UTF_8));
    return new UserCouponIssueCommand(requestId, shopCouponUuid, userId, IssueSource.CLAIM, null);
  }
}
