package com.teamon5.livepick.couponissue.application.facade;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.couponissue.application.client.ShopCouponIssueLock;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueCommand;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueResult;
import com.teamon5.livepick.couponissue.application.service.UserCouponCommandService;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponIssueTarget;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponCommandService;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponQueryService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class UserCouponIssueFacade {

  private final ShopCouponCommandService shopCouponCommandService;
  private final ShopCouponQueryService shopCouponQueryService;
  private final CouponQueryService couponQueryService;
  private final UserCouponCommandService userCouponCommandService;
  private final ShopCouponIssueLock shopCouponIssueLock;
  private final TransactionTemplate transactionTemplate;

  // 일반 받기와 라이브 발급이 모두 이 함수를 쓴다. 쇼핑몰 쿠폰 락은 트랜잭션 밖에서 잡고 커밋이 끝난 뒤에 푼다.
  // 몰리는 요청은 트랜잭션을 열기 전에 락에서 기다리므로 DB 커넥션을 잡지 않는다.
  public UserCouponIssueResult issue(UserCouponIssueCommand command) {
    return shopCouponIssueLock.executeWithLock(command.shopCouponUuid(),
        () -> transactionTemplate.execute(status -> issueInTransaction(command)));
  }

  // 쿠폰 행을 먼저 잠가야 같은 requestId의 동시 요청이 직렬화되어, 뒤 요청이 앞 요청의 커밋 결과를 재발급 대신 받는다.
  private UserCouponIssueResult issueInTransaction(UserCouponIssueCommand command) {
    LocalDateTime now = LocalDateTime.now();
    shopCouponCommandService.lockForIssue(command.shopCouponUuid());
    Optional<UserCoupon> issued = userCouponCommandService.findByIssueRequestId(
        command.requestId());
    if (issued.isPresent()) {
      return UserCouponIssueResult.replay(issued.get(), command.shopCouponUuid());
    }
    if (command.source() == IssueSource.CLAIM) {
      return claimInTransaction(command, now);
    }
    ShopCouponIssueTarget target = shopCouponQueryService.getIssueTarget(
        command.shopCouponUuid(), now);
    CouponResult coupon = couponQueryService.getCouponsByIds(List.of(target.couponId()))
        .get(target.couponId());
    shopCouponCommandService.increaseIssuedQuantity(target.shopCouponId());
    UserCoupon userCoupon = userCouponCommandService.issue(command, target, coupon, now);
    return UserCouponIssueResult.first(userCoupon, command.shopCouponUuid());
  }

  // 일반 받기는 받기 전용 검증(받을 수 있는 기간·개수)과 사용자별 제한을 거친다.
  private UserCouponIssueResult claimInTransaction(UserCouponIssueCommand command,
      LocalDateTime now) {
    ShopCouponClaimTarget target = shopCouponQueryService.getClaimTarget(
        command.shopCouponUuid(), now);
    CouponResult coupon = couponQueryService.getCouponsByIds(List.of(target.couponId()))
        .get(target.couponId());
    shopCouponCommandService.increaseIssuedQuantity(target.shopCouponId());
    UserCoupon userCoupon = userCouponCommandService.claim(command.userId(), target, coupon,
        command.requestId(), now);
    return UserCouponIssueResult.first(userCoupon, command.shopCouponUuid());
  }
}
