package com.teamon5.livepick.couponissue.application.service;

import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import java.util.Collection;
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
}
