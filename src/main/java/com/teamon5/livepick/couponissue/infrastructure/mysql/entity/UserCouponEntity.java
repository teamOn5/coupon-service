package com.teamon5.livepick.couponissue.infrastructure.mysql.entity;

import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "user_coupon", indexes = {
    @Index(name = "idx_user_coupon_user_status_expires",
        columnList = "user_id, status, expires_at"),
    @Index(name = "idx_user_coupon_order", columnList = "order_id"),
    @Index(name = "idx_user_coupon_status_reserved", columnList = "status, reserved_at")})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserCouponEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "user_coupon_id")
  private Long id;

  @Column(name = "user_coupon_uuid", nullable = false, unique = true, length = 36,
      updatable = false)
  private UUID userCouponUuid;

  @Column(name = "shop_coupon_id", nullable = false, updatable = false)
  private Long shopCouponId;

  @Column(name = "user_id", nullable = false, length = 36, updatable = false)
  private UUID userId;

  @Column(name = "shop_id", nullable = false, length = 36, updatable = false)
  private UUID shopId;

  @Column(name = "coupon_name", nullable = false, length = 100, updatable = false)
  private String couponName;

  @Column(name = "coupon_description", length = 500, updatable = false)
  private String couponDescription;

  @Enumerated(EnumType.STRING)
  @Column(name = "discount_type", nullable = false, length = 20, updatable = false)
  private DiscountType discountType;

  @Column(name = "discount_amount", precision = 12, scale = 2, updatable = false)
  private BigDecimal discountAmount;

  @Column(name = "discount_rate", precision = 5, scale = 2, updatable = false)
  private BigDecimal discountRate;

  @Column(name = "max_discount_amount", precision = 12, scale = 2, updatable = false)
  private BigDecimal maxDiscountAmount;

  @Column(name = "minimum_order_amount", nullable = false, precision = 12, scale = 2,
      updatable = false)
  private BigDecimal minimumOrderAmount;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private UserCouponStatus status;

  @Enumerated(EnumType.STRING)
  @Column(name = "source", nullable = false, length = 20, updatable = false)
  private IssueSource source;

  @Column(name = "live_id", length = 36, updatable = false)
  private UUID liveId;

  @Column(name = "issue_request_id", unique = true, length = 36, updatable = false)
  private UUID issueRequestId;

  @Column(name = "order_id", length = 36)
  private UUID orderId;

  @Column(name = "issued_at", nullable = false, updatable = false)
  private LocalDateTime issuedAt;

  @Column(name = "expires_at", nullable = false)
  private LocalDateTime expiresAt;

  @Column(name = "reserved_at")
  private LocalDateTime reservedAt;

  @Column(name = "used_at")
  private LocalDateTime usedAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  public UserCouponEntity(Long id, UUID userCouponUuid, Long shopCouponId, UUID userId,
      UUID shopId, String couponName, String couponDescription, DiscountType discountType,
      BigDecimal discountAmount, BigDecimal discountRate, BigDecimal maxDiscountAmount,
      BigDecimal minimumOrderAmount, UserCouponStatus status, IssueSource source, UUID liveId,
      UUID issueRequestId, UUID orderId, LocalDateTime issuedAt, LocalDateTime expiresAt,
      LocalDateTime reservedAt, LocalDateTime usedAt, LocalDateTime updatedAt) {
    this.id = id;
    this.userCouponUuid = userCouponUuid;
    this.shopCouponId = shopCouponId;
    this.userId = userId;
    this.shopId = shopId;
    this.couponName = couponName;
    this.couponDescription = couponDescription;
    this.discountType = discountType;
    this.discountAmount = discountAmount;
    this.discountRate = discountRate;
    this.maxDiscountAmount = maxDiscountAmount;
    this.minimumOrderAmount = minimumOrderAmount;
    this.status = status;
    this.source = source;
    this.liveId = liveId;
    this.issueRequestId = issueRequestId;
    this.orderId = orderId;
    this.issuedAt = issuedAt;
    this.expiresAt = expiresAt;
    this.reservedAt = reservedAt;
    this.usedAt = usedAt;
    this.updatedAt = updatedAt;
  }
}
