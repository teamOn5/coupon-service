package com.teamon5.livepick.couponissue.application.service;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface UserCouponQueryService {

  Set<Long> getClaimedShopCouponIds(UUID userId, Collection<Long> shopCouponIds);
}
