package com.teamon5.livepick.shopcoupon.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class ShopCoupon {

  private static final int DEFAULT_PER_USER_LIMIT = 1;

  private Long id;
  private final UUID shopCouponUuid;
  private final Long couponId;
  private final UUID shopId;
  private final CouponType couponType;
  private final Integer unlockViewerCount;
  private final Integer totalQuantity;
  private final int issuedQuantity;
  private final int perUserLimit;

  @Getter(AccessLevel.NONE)
  private final IssuePeriod issuePeriod;
  private final boolean active;
  private final ShopCouponStatus status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime deletedAt;

  private ShopCoupon(UUID shopCouponUuid, Long couponId, UUID shopId, CouponType couponType,
      Integer unlockViewerCount, Integer totalQuantity, int issuedQuantity, int perUserLimit,
      IssuePeriod issuePeriod, boolean active, ShopCouponStatus status) {
    validateCouponType(couponType, unlockViewerCount);
    validateQuantity(totalQuantity, issuedQuantity);
    validatePerUserLimit(perUserLimit);
    this.shopCouponUuid = Objects.requireNonNull(shopCouponUuid);
    this.couponId = Objects.requireNonNull(couponId);
    this.shopId = Objects.requireNonNull(shopId);
    this.couponType = couponType;
    this.unlockViewerCount = unlockViewerCount;
    this.totalQuantity = totalQuantity;
    this.issuedQuantity = issuedQuantity;
    this.perUserLimit = perUserLimit;
    this.issuePeriod = Objects.requireNonNull(issuePeriod);
    this.active = active;
    this.status = Objects.requireNonNull(status);
  }

  public static ShopCoupon create(Long couponId, UUID shopId, CouponType couponType,
      Integer unlockViewerCount, Integer totalQuantity, Integer perUserLimit,
      LocalDateTime startAt, LocalDateTime endAt) {
    IssuePeriod issuePeriod = new IssuePeriod(startAt, endAt);
    return new ShopCoupon(UUID.randomUUID(), couponId, shopId, couponType, unlockViewerCount,
        totalQuantity, 0, perUserLimit == null ? DEFAULT_PER_USER_LIMIT : perUserLimit,
        issuePeriod, true, issuePeriod.statusAt(LocalDateTime.now()));
  }

  public static ShopCoupon restore(Long id, UUID shopCouponUuid, Long couponId, UUID shopId,
      CouponType couponType, Integer unlockViewerCount, Integer totalQuantity,
      int issuedQuantity, int perUserLimit, LocalDateTime startAt, LocalDateTime endAt,
      boolean active, ShopCouponStatus status, LocalDateTime createdAt, LocalDateTime updatedAt,
      LocalDateTime deletedAt) {
    ShopCoupon shopCoupon = new ShopCoupon(shopCouponUuid, couponId, shopId, couponType,
        unlockViewerCount, totalQuantity, issuedQuantity, perUserLimit,
        new IssuePeriod(startAt, endAt), active, status);
    shopCoupon.id = id;
    shopCoupon.createdAt = createdAt;
    shopCoupon.updatedAt = updatedAt;
    shopCoupon.deletedAt = deletedAt;
    return shopCoupon;
  }

  public LocalDateTime getStartAt() {
    return issuePeriod.startAt();
  }

  public LocalDateTime getEndAt() {
    return issuePeriod.endAt();
  }

  public boolean isSoldOut() {
    return totalQuantity != null && issuedQuantity >= totalQuantity;
  }

  public boolean isDeleted() {
    return deletedAt != null;
  }

  public boolean belongsTo(UUID shopId) {
    return this.shopId.equals(shopId);
  }

  // 발급 기간은 status 컬럼이 아니라 현재 시각으로 판단한다. status는 시간이 지나도 갱신되지 않기 때문이다.
  public void validateClaimableAt(LocalDateTime now) {
    if (couponType == CouponType.LIVE) {
      throw new BusinessException(ShopCouponErrorCode.LIVE_COUPON_NOT_CLAIMABLE);
    }
    validateInIssuePeriod(now);
  }

  // 내부 발급은 쿠폰 종류 대신 발급 경로와 맞는지를 호출한 쪽에서 확인한다. 여기서는 기간·활성·수량만 본다.
  public void validateIssuableAt(LocalDateTime now) {
    validateInIssuePeriod(now);
    if (isSoldOut()) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_SOLD_OUT);
    }
  }

  private void validateInIssuePeriod(LocalDateTime now) {
    if (isDeleted() || !active || issuePeriod.statusAt(now) != ShopCouponStatus.ISSUING) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_CLAIMABLE);
    }
  }

  // 수정 규칙은 명세를 따른다. 발급 중에는 발급 시작 시각을 바꿀 수 없고 종료 시각은 늘리기만 한다.
  // 발급 수량 검사는 호출한 쪽에서 쿠폰 행을 잠근 뒤 수행해야 발급과 경합하지 않는다.
  public ShopCoupon update(Integer nextTotalQuantity, Integer nextPerUserLimit,
      LocalDateTime nextStartAt, LocalDateTime nextEndAt, Boolean nextActive, LocalDateTime now) {
    Integer totalQuantity = nextTotalQuantity == null ? this.totalQuantity : nextTotalQuantity;
    int perUserLimit = nextPerUserLimit == null ? this.perUserLimit : nextPerUserLimit;
    LocalDateTime startAt = nextStartAt == null ? getStartAt() : nextStartAt;
    LocalDateTime endAt = nextEndAt == null ? getEndAt() : nextEndAt;
    boolean active = nextActive == null ? this.active : nextActive;
    validateUpdatable(totalQuantity, perUserLimit, startAt, endAt, now);

    IssuePeriod issuePeriod = new IssuePeriod(startAt, endAt);
    ShopCouponStatus status = active ? issuePeriod.statusAt(now) : ShopCouponStatus.INACTIVE;
    ShopCoupon updated = new ShopCoupon(shopCouponUuid, couponId, shopId, couponType,
        unlockViewerCount, totalQuantity, issuedQuantity, perUserLimit, issuePeriod, active,
        status);
    updated.id = id;
    updated.createdAt = createdAt;
    updated.updatedAt = updatedAt;
    updated.deletedAt = deletedAt;
    return updated;
  }

  private void validateUpdatable(Integer totalQuantity, int perUserLimit, LocalDateTime startAt,
      LocalDateTime endAt, LocalDateTime now) {
    boolean issuedBeyondTotal = totalQuantity != null && totalQuantity < issuedQuantity;
    boolean perUserLimitDecreased = perUserLimit < this.perUserLimit;
    boolean startChangedAfterStart = !startAt.equals(getStartAt()) && !now.isBefore(getStartAt());
    boolean endChangedWhileEnded = !endAt.equals(getEndAt()) && !now.isBefore(getEndAt());
    boolean endShortenedWhileIssuing = !endAt.equals(getEndAt()) && endAt.isBefore(getEndAt())
        && !now.isBefore(getStartAt());
    if (issuedBeyondTotal || perUserLimitDecreased || startChangedAfterStart
        || endChangedWhileEnded || endShortenedWhileIssuing) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_UPDATE_NOT_ALLOWED);
    }
  }

  // LIVE 쿠폰은 누적 접속자 수가 조건에 닿아야 공개되므로 조건 값이 필요하고, 0은 즉시 공개를 뜻한다.
  private static void validateCouponType(CouponType couponType, Integer unlockViewerCount) {
    boolean valid = couponType == CouponType.LIVE
        ? unlockViewerCount != null && unlockViewerCount >= 0
        : couponType == CouponType.GENERAL && unlockViewerCount == null;
    if (!valid) {
      throw new BusinessException(ShopCouponErrorCode.INVALID_COUPON_TYPE);
    }
  }

  private static void validateQuantity(Integer totalQuantity, int issuedQuantity) {
    boolean validTotal = totalQuantity == null || totalQuantity >= 1;
    boolean validIssued = issuedQuantity >= 0
        && (totalQuantity == null || issuedQuantity <= totalQuantity);
    if (!validTotal || !validIssued) {
      throw new BusinessException(ShopCouponErrorCode.INVALID_ISSUE_QUANTITY);
    }
  }

  private static void validatePerUserLimit(int perUserLimit) {
    if (perUserLimit < 1) {
      throw new BusinessException(ShopCouponErrorCode.INVALID_PER_USER_LIMIT);
    }
  }
}
