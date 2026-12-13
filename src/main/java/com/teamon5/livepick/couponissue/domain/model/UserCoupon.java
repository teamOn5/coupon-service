package com.teamon5.livepick.couponissue.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;

@Getter
public class UserCoupon {

  private Long id;
  private final UUID userCouponUuid;
  private final Long shopCouponId;
  private final UUID userId;
  private final UUID shopId;
  private final CouponSnapshot couponSnapshot;
  private final UserCouponStatus status;
  private final IssueSource source;
  private final UUID liveId;
  private final UUID issueRequestId;
  private final UUID orderId;
  private final LocalDateTime issuedAt;
  private final LocalDateTime expiresAt;
  private final LocalDateTime reservedAt;
  private final LocalDateTime usedAt;
  private LocalDateTime updatedAt;

  private UserCoupon(UUID userCouponUuid, Long shopCouponId, UUID userId, UUID shopId,
      CouponSnapshot couponSnapshot, UserCouponStatus status, IssueSource source, UUID liveId,
      UUID issueRequestId, UUID orderId, LocalDateTime issuedAt, LocalDateTime expiresAt,
      LocalDateTime reservedAt, LocalDateTime usedAt) {
    validateSource(source, liveId);
    validateExpiresAt(issuedAt, expiresAt);
    validateStatus(status, orderId, reservedAt, usedAt);
    this.userCouponUuid = Objects.requireNonNull(userCouponUuid);
    this.shopCouponId = Objects.requireNonNull(shopCouponId);
    this.userId = Objects.requireNonNull(userId);
    this.shopId = Objects.requireNonNull(shopId);
    this.couponSnapshot = Objects.requireNonNull(couponSnapshot);
    this.status = status;
    this.source = source;
    this.liveId = liveId;
    this.issueRequestId = issueRequestId;
    this.orderId = orderId;
    this.issuedAt = issuedAt;
    this.expiresAt = expiresAt;
    this.reservedAt = reservedAt;
    this.usedAt = usedAt;
  }

  public static UserCoupon create(Long shopCouponId, UUID userId, UUID shopId,
      CouponSnapshot couponSnapshot, IssueSource source, UUID liveId, UUID issueRequestId,
      LocalDateTime issuedAt, LocalDateTime expiresAt) {
    return new UserCoupon(UUID.randomUUID(), shopCouponId, userId, shopId, couponSnapshot,
        UserCouponStatus.ISSUED, source, liveId, issueRequestId, null, issuedAt, expiresAt, null,
        null);
  }

  public static UserCoupon restore(Long id, UUID userCouponUuid, Long shopCouponId, UUID userId,
      UUID shopId, CouponSnapshot couponSnapshot, UserCouponStatus status, IssueSource source,
      UUID liveId, UUID issueRequestId, UUID orderId, LocalDateTime issuedAt,
      LocalDateTime expiresAt, LocalDateTime reservedAt, LocalDateTime usedAt,
      LocalDateTime updatedAt) {
    UserCoupon userCoupon = new UserCoupon(userCouponUuid, shopCouponId, userId, shopId,
        couponSnapshot, status, source, liveId, issueRequestId, orderId, issuedAt, expiresAt,
        reservedAt, usedAt);
    userCoupon.id = id;
    userCoupon.updatedAt = updatedAt;
    return userCoupon;
  }

  // 만료 시 상태를 바꾸는 처리가 없어 기간이 지난 쿠폰도 ISSUED로 저장되어 있으므로 시각으로 판단한다.
  public UserCouponStatus statusAt(LocalDateTime now) {
    if (status == UserCouponStatus.ISSUED && !expiresAt.isAfter(now)) {
      return UserCouponStatus.EXPIRED;
    }
    return status;
  }

  public UserCoupon reserve(UUID orderId, LocalDateTime now) {
    if (status != UserCouponStatus.ISSUED) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
    }
    return changeTo(UserCouponStatus.RESERVED, orderId, now, null, now);
  }

  public UserCoupon markUsed(LocalDateTime now) {
    if (status != UserCouponStatus.RESERVED) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
    }
    return changeTo(UserCouponStatus.USED, orderId, reservedAt, now, now);
  }

  // 되돌릴 때 기간이 지났으면 ISSUED가 아니라 EXPIRED가 된다.
  public UserCoupon release(LocalDateTime now) {
    if (status != UserCouponStatus.RESERVED && status != UserCouponStatus.USED) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
    }
    UserCouponStatus next = expiresAt.isAfter(now)
        ? UserCouponStatus.ISSUED
        : UserCouponStatus.EXPIRED;
    return changeTo(next, orderId, null, null, now);
  }

  private UserCoupon changeTo(UserCouponStatus nextStatus, UUID nextOrderId,
      LocalDateTime nextReservedAt, LocalDateTime nextUsedAt, LocalDateTime now) {
    return restore(id, userCouponUuid, shopCouponId, userId, shopId, couponSnapshot, nextStatus,
        source, liveId, issueRequestId, nextOrderId, issuedAt, expiresAt, nextReservedAt,
        nextUsedAt, now);
  }

  private static void validateSource(IssueSource source, UUID liveId) {
    boolean valid = source == IssueSource.LIVE
        ? liveId != null
        : (source == IssueSource.CLAIM || source == IssueSource.SYSTEM) && liveId == null;
    if (!valid) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_ISSUE_SOURCE);
    }
  }

  private static void validateExpiresAt(LocalDateTime issuedAt, LocalDateTime expiresAt) {
    if (issuedAt == null || expiresAt == null || !issuedAt.isBefore(expiresAt)) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_EXPIRES_AT);
    }
  }

  // 예약은 30분이 지나면 되돌리므로 예약 시각이 필요하고, 예약·사용 쿠폰은 어느 주문에 걸렸는지 알아야 복원할 수 있다.
  private static void validateStatus(UserCouponStatus status, UUID orderId,
      LocalDateTime reservedAt, LocalDateTime usedAt) {
    if (status == null) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
    }
    boolean valid = switch (status) {
      case ISSUED -> reservedAt == null && usedAt == null;
      case RESERVED -> orderId != null && reservedAt != null && usedAt == null;
      case USED -> orderId != null && usedAt != null;
      case EXPIRED -> usedAt == null;
    };
    if (!valid) {
      throw new BusinessException(CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
    }
  }
}
