package com.teamon5.livepick.couponissue.application.service;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSearchCondition;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSummaryResult;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface UserCouponQueryService {

  Set<Long> getClaimedShopCouponIds(UUID userId, Collection<Long> shopCouponIds);

  PageResult<UserCouponSummaryResult> getMyCoupons(UserCouponSearchCondition condition);
}
