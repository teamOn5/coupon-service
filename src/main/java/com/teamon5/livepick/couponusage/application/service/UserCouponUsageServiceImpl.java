package com.teamon5.livepick.couponusage.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventTopics;
import com.msa.common.event.coupon.CouponReservationCanceledEvent;
import com.teamon5.livepick.couponissue.application.service.UserCouponCommandService;
import com.teamon5.livepick.couponissue.application.service.UserCouponQueryService;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponusage.application.dto.UserCouponReservationResult;
import com.teamon5.livepick.couponusage.domain.exception.CouponUsageErrorCode;
import com.teamon5.livepick.couponusage.domain.repository.CouponUsageOutboxRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCouponUsageServiceImpl implements UserCouponUsageService {

  private static final Duration RESERVATION_TTL = Duration.ofHours(1);

  private static final String PAID_AFTER_RELEASE = "PAID_AFTER_RESERVATION_RELEASED";

  private final UserCouponCommandService userCouponCommandService;
  private final UserCouponQueryService userCouponQueryService;
  private final CouponUsageOutboxRepository couponUsageOutboxRepository;

  @Override
  @Transactional
  public void recordUsageCanceled(UUID userCouponUuid, UUID orderId, UUID shopId,
      LocalDateTime now) {
    Instant occurredAt = now.atZone(ZoneId.systemDefault()).toInstant();
    CouponReservationCanceledEvent payload = new CouponReservationCanceledEvent(orderId, userCouponUuid,
        shopId, PAID_AFTER_RELEASE, occurredAt);
    couponUsageOutboxRepository.save(EventTopics.COUPON_EVENTS,
        EventEnvelope.of(payload, occurredAt));
  }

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

  // 한 주문의 쿠폰은 여러 장이므로 주문 ID로 묶인 쿠폰을 모두 함께 처리한다.
  // 예약 상태면 사용 완료, 이미 풀린 쿠폰이면(결제 뒤늦게 도착) 결제 쪽 환불을 위해 취소 이벤트를 남긴다.
  @Override
  @Transactional
  public void markUsedByOrder(UUID orderId, LocalDateTime now) {
    List<UserCoupon> released = new ArrayList<>();
    for (UserCoupon userCoupon : userCouponCommandService.getForUpdateByOrderId(orderId)) {
      switch (userCoupon.getStatus()) {
        case RESERVED -> userCouponCommandService.save(userCoupon.markUsed(now));
        case USED -> {
        // 이미 사용 완료된 쿠폰이다. 같은 이벤트가 다시 와도 아무 일도 하지 않는다.
        }
        default -> released.add(userCoupon);
      }
    }
    if (!released.isEmpty()) {
      // 결제 쪽 환불은 주문당 한 번이면 된다. 1.8.0 DTO가 쿠폰 한 장 기준이라 첫 쿠폰을 대표로 싣는다.
      UserCoupon first = released.get(0);
      recordUsageCanceled(first.getUserCouponUuid(), orderId, first.getShopId(), now);
    }
  }

  @Override
  @Transactional
  public void releaseByOrder(UUID orderId, LocalDateTime now) {
    for (UserCoupon userCoupon : userCouponCommandService.getForUpdateByOrderId(orderId)) {
      if (userCoupon.getStatus() == UserCouponStatus.RESERVED
          || userCoupon.getStatus() == UserCouponStatus.USED) {
        userCouponCommandService.save(userCoupon.release(now));
      }
    }
  }

  @Override
  @Transactional
  public int releaseStaleReservations(LocalDateTime now) {
    LocalDateTime reservedBefore = now.minus(RESERVATION_TTL);
    int released = 0;
    for (UUID orderId : staleOrderIds(reservedBefore)) {
      for (UserCoupon userCoupon : userCouponCommandService.getForUpdateByOrderId(orderId)) {
        if (userCoupon.getStatus() == UserCouponStatus.RESERVED) {
          userCouponCommandService.save(userCoupon.release(now));
          released++;
        }
      }
    }
    return released;
  }

  private Set<UUID> staleOrderIds(LocalDateTime reservedBefore) {
    return userCouponQueryService.getReservedBefore(reservedBefore).stream()
        .map(UserCoupon::getOrderId)
        .collect(Collectors.toSet());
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

