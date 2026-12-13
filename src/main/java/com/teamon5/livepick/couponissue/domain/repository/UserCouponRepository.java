package com.teamon5.livepick.couponissue.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserCouponRepository {

  UserCoupon save(UserCoupon userCoupon);

  Optional<UserCoupon> findByUserCouponUuid(UUID userCouponUuid);

  Optional<UserCoupon> findByIssueRequestId(UUID issueRequestId);

  Optional<UserCoupon> findForUpdateByUserCouponUuid(UUID userCouponUuid);

  List<UserCoupon> findForUpdateByOrderId(UUID orderId);

  List<UserCoupon> findReservedBefore(LocalDateTime reservedAt);

  List<Long> findIssuedShopCouponIds(UUID userId, Collection<Long> shopCouponIds);

  long countByShopCouponIdAndUserId(Long shopCouponId, UUID userId);

  PageResult<UserCoupon> searchByUser(UUID userId, UUID shopId, UserCouponStatus status,
      LocalDateTime now, int page, int size);
}
