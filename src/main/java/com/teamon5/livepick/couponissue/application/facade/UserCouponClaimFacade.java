package com.teamon5.livepick.couponissue.application.facade;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.couponissue.application.dto.UserCouponClaimResult;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueCommand;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueResult;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserCouponClaimFacade {

  private final UserCouponIssueFacade userCouponIssueFacade;

  // 일반 받기도 라이브 발급과 같은 함수(UserCouponIssueFacade.issue)를 거친다.
  public UserCouponClaimResult claimGeneralCoupon(UUID userId, UUID shopCouponUuid) {
    validateLoggedIn(userId);
    UserCouponIssueResult result = userCouponIssueFacade.issue(
        UserCouponIssueCommand.claim(userId, shopCouponUuid));
    return UserCouponClaimResult.of(result.userCoupon(), result.shopCouponUuid());
  }

  private void validateLoggedIn(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }
}
