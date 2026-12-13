package com.teamon5.livepick.couponissue.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSearchCondition;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSummaryResult;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserCouponQueryServiceImpl implements UserCouponQueryService {

  private final UserCouponRepository userCouponRepository;

  @Override
  public Set<Long> getClaimedShopCouponIds(UUID userId, Collection<Long> shopCouponIds) {
    if (userId == null || shopCouponIds.isEmpty()) {
      return Set.of();
    }
    return Set.copyOf(userCouponRepository.findIssuedShopCouponIds(userId, shopCouponIds));
  }

  @Override
  public PageResult<UserCouponSummaryResult> getMyCoupons(UserCouponSearchCondition condition) {
    validateLoggedIn(condition.userId());
    LocalDateTime now = LocalDateTime.now();
    return userCouponRepository.searchByUser(condition.userId(), condition.shopId(),
            condition.status(), now, condition.page(), condition.size())
        .map(userCoupon -> UserCouponSummaryResult.of(userCoupon, now, condition.orderAmount()));
  }

  @Override
  public List<UserCoupon> getReservedBefore(LocalDateTime reservedAt) {
    return userCouponRepository.findReservedBefore(reservedAt);
  }

  private void validateLoggedIn(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }
}
