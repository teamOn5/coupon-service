package com.teamon5.livepick.couponissue.application.facade;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueCommand;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueResult;
import com.teamon5.livepick.couponissue.application.service.UserCouponCommandService;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponIssueTarget;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponCommandService;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCouponIssueFacade {

  private final ShopCouponCommandService shopCouponCommandService;
  private final ShopCouponQueryService shopCouponQueryService;
  private final CouponQueryService couponQueryService;
  private final UserCouponCommandService userCouponCommandService;

  // 쿠폰 행을 먼저 잠가야 같은 requestId의 동시 요청이 직렬화되어, 뒤 요청이 앞 요청의 커밋 결과를 재발급 대신 받는다.
  @Transactional
  public UserCouponIssueResult issue(UserCouponIssueCommand command) {
    LocalDateTime now = LocalDateTime.now();
    shopCouponCommandService.lockForIssue(command.shopCouponUuid());
    Optional<UserCoupon> issued = userCouponCommandService.findByIssueRequestId(
        command.requestId());
    if (issued.isPresent()) {
      return UserCouponIssueResult.replay(issued.get(), command.shopCouponUuid());
    }
    ShopCouponIssueTarget target = shopCouponQueryService.getIssueTarget(
        command.shopCouponUuid(), now);
    CouponResult coupon = couponQueryService.getCouponsByIds(List.of(target.couponId()))
        .get(target.couponId());
    shopCouponCommandService.increaseIssuedQuantity(target.shopCouponId());
    UserCoupon userCoupon = userCouponCommandService.issue(command, target, coupon, now);
    return UserCouponIssueResult.first(userCoupon, command.shopCouponUuid());
  }
}
