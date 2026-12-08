package com.teamon5.livepick.couponissue.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCouponCommandServiceImpl implements UserCouponCommandService {

  private final UserCouponRepository userCouponRepository;

  @Override
  @Transactional
  public UserCoupon claim(UUID userId, ShopCouponClaimTarget target, CouponResult coupon,
      LocalDateTime now) {
    long claimed = userCouponRepository.countByShopCouponIdAndUserId(target.shopCouponId(), userId);
    if (claimed >= target.perUserLimit()) {
      throw new BusinessException(CouponIssueErrorCode.CLAIM_LIMIT_EXCEEDED);
    }
    return userCouponRepository.save(UserCoupon.create(target.shopCouponId(), userId,
        target.shopId(), toSnapshot(coupon), IssueSource.CLAIM, null, null, now, target.endAt()));
  }

  private CouponSnapshot toSnapshot(CouponResult coupon) {
    return new CouponSnapshot(coupon.name(), coupon.description(),
        DiscountType.valueOf(coupon.discountType().name()), coupon.discountAmount(),
        coupon.discountRate(), coupon.maxDiscountAmount(), coupon.minimumOrderAmount());
  }
}
