package com.teamon5.livepick.couponissue.application.service;

import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueCommand;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponIssueTarget;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserCouponCommandService {

  UserCoupon claim(UUID userId, ShopCouponClaimTarget target, CouponResult coupon,
      UUID issueRequestId, LocalDateTime now);

  UserCoupon issue(UserCouponIssueCommand command, ShopCouponIssueTarget target,
      CouponResult coupon, LocalDateTime now);

  Optional<UserCoupon> findByIssueRequestId(UUID issueRequestId);

  // 호출한 트랜잭션이 끝날 때까지 행을 잠근다.
  Optional<UserCoupon> getForUpdate(UUID userCouponUuid);

  // 같은 주문의 쿠폰을 모두 잠근다.
  List<UserCoupon> getForUpdateByOrderId(UUID orderId);

  UserCoupon save(UserCoupon userCoupon);
}
