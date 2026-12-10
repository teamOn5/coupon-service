package com.teamon5.livepick.couponusage.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.couponissue.application.service.UserCouponCommandService;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponusage.application.dto.UserCouponReservationResult;
import com.teamon5.livepick.couponusage.domain.exception.CouponUsageErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCouponUsageServiceImpl implements UserCouponUsageService {

  private final UserCouponCommandService userCouponCommandService;

  @Override
  @Transactional
  public UserCouponReservationResult reserve(UUID userCouponUuid, UUID userId, UUID shopId,
      UUID orderId, BigDecimal orderAmount, LocalDateTime now) {
    UserCoupon userCoupon = findForUpdate(userCouponUuid);
    validateOwner(userCoupon, userId);
    validateShop(userCoupon, shopId);
    BigDecimal discountAmount = userCoupon.getCouponSnapshot().discountFor(orderAmount);
    UserCouponStatus current = userCoupon.statusAt(now);
    if (current == UserCouponStatus.RESERVED) {
      return reservedAgain(userCoupon, orderId, discountAmount);
    }
    validateReservable(current, userCoupon, orderAmount);
    UserCoupon reserved = userCouponCommandService.save(userCoupon.reserve(orderId, now));
    return UserCouponReservationResult.of(reserved, discountAmount);
  }

  private UserCouponReservationResult reservedAgain(UserCoupon userCoupon, UUID orderId,
      BigDecimal discountAmount) {
    if (!orderId.equals(userCoupon.getOrderId())) {
      throw new BusinessException(CouponUsageErrorCode.USER_COUPON_RESERVED_BY_OTHER_ORDER);
    }
    return UserCouponReservationResult.of(userCoupon, discountAmount);
  }

  private void validateReservable(UserCouponStatus current, UserCoupon userCoupon,
      BigDecimal orderAmount) {
    if (current == UserCouponStatus.USED) {
      throw new BusinessException(CouponUsageErrorCode.USER_COUPON_ALREADY_USED);
    }
    if (current == UserCouponStatus.EXPIRED) {
      throw new BusinessException(CouponUsageErrorCode.USER_COUPON_EXPIRED);
    }
    if (!userCoupon.getCouponSnapshot().isApplicableTo(orderAmount)) {
      throw new BusinessException(CouponUsageErrorCode.MIN_ORDER_AMOUNT_NOT_MET);
    }
  }

  private void validateOwner(UserCoupon userCoupon, UUID userId) {
    if (!userCoupon.getUserId().equals(userId)) {
      throw new BusinessException(CouponUsageErrorCode.USER_COUPON_FORBIDDEN);
    }
  }

  private void validateShop(UserCoupon userCoupon, UUID shopId) {
    if (!userCoupon.getShopId().equals(shopId)) {
      throw new BusinessException(CouponUsageErrorCode.USER_COUPON_SHOP_MISMATCH);
    }
  }

  private UserCoupon findForUpdate(UUID userCouponUuid) {
    return userCouponCommandService.getForUpdate(userCouponUuid)
        .orElseThrow(() -> new BusinessException(CouponUsageErrorCode.USER_COUPON_NOT_FOUND));
  }
}
