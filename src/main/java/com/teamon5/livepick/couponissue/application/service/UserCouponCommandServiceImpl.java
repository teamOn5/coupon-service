package com.teamon5.livepick.couponissue.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.couponissue.application.dto.UserCouponIssueCommand;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponIssueTarget;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCouponCommandServiceImpl implements UserCouponCommandService {

  private final UserCouponRepository userCouponRepository;

  @Override
  @Transactional
  public UserCoupon claim(UUID userId, ShopCouponClaimTarget target, CouponResult coupon,
      UUID issueRequestId, LocalDateTime now) {
    validatePerUserLimit(target.shopCouponId(), userId, target.perUserLimit());
    return userCouponRepository.save(UserCoupon.create(target.shopCouponId(), userId,
        target.shopId(), toSnapshot(coupon), IssueSource.CLAIM, null, issueRequestId, now,
        target.endAt()));
  }

  @Override
  @Transactional
  public UserCoupon issue(UserCouponIssueCommand command, ShopCouponIssueTarget target,
      CouponResult coupon, LocalDateTime now) {
    validateSourceMatches(command.source(), target.couponType());
    validatePerUserLimit(target.shopCouponId(), command.userId(), target.perUserLimit());
    return userCouponRepository.save(UserCoupon.create(target.shopCouponId(), command.userId(),
        target.shopId(), toSnapshot(coupon), command.source(), command.liveId(),
        command.requestId(), now, target.endAt()));
  }

  @Override
  public Optional<UserCoupon> findByIssueRequestId(UUID issueRequestId) {
    return userCouponRepository.findByIssueRequestId(issueRequestId);
  }

  // 명세: LIVE 발급은 LIVE 쿠폰, SYSTEM 발급은 GENERAL 쿠폰에만 쓴다. CLAIM은 받기 API 전용이라 여기서 받지 않는다.
  private static void validateSourceMatches(IssueSource source, CouponType couponType) {
    boolean matched = switch (source) {
      case LIVE -> couponType == CouponType.LIVE;
      case SYSTEM -> couponType == CouponType.GENERAL;
      case CLAIM -> false;
    };
    if (!matched) {
      throw new BusinessException(CouponIssueErrorCode.ISSUE_SOURCE_MISMATCH);
    }
  }

  private void validatePerUserLimit(Long shopCouponId, UUID userId, int perUserLimit) {
    long claimed = userCouponRepository.countByShopCouponIdAndUserId(shopCouponId, userId);
    if (claimed >= perUserLimit) {
      throw new BusinessException(CouponIssueErrorCode.CLAIM_LIMIT_EXCEEDED);
    }
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public Optional<UserCoupon> getForUpdate(UUID userCouponUuid) {
    return userCouponRepository.findForUpdateByUserCouponUuid(userCouponUuid);
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public List<UserCoupon> getForUpdateByOrderId(UUID orderId) {
    return userCouponRepository.findForUpdateByOrderId(orderId);
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public UserCoupon save(UserCoupon userCoupon) {
    return userCouponRepository.save(userCoupon);
  }

  private CouponSnapshot toSnapshot(CouponResult coupon) {
    return new CouponSnapshot(coupon.name(), coupon.description(),
        DiscountType.valueOf(coupon.discountType().name()), coupon.discountAmount(),
        coupon.discountRate(), coupon.maxDiscountAmount(), coupon.minimumOrderAmount());
  }
}
