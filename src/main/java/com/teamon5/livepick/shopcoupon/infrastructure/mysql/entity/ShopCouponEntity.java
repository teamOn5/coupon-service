package com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "shop_coupon", indexes = @Index(name = "idx_shop_coupon_shop_type_deleted",
    columnList = "shop_id, coupon_type, deleted_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopCouponEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "shop_coupon_id")
  private Long id;

  @Column(name = "shop_coupon_uuid", nullable = false, unique = true, length = 36,
      updatable = false)
  private UUID shopCouponUuid;

  @Column(name = "coupon_id", nullable = false, updatable = false)
  private Long couponId;

  @Column(name = "shop_id", nullable = false, length = 36, updatable = false)
  private UUID shopId;

  @Enumerated(EnumType.STRING)
  @Column(name = "coupon_type", nullable = false, length = 20, updatable = false)
  private CouponType couponType;

  @Column(name = "unlock_viewer_count")
  private Integer unlockViewerCount;

  @Column(name = "total_quantity")
  private Integer totalQuantity;

  @Column(name = "issued_quantity", nullable = false)
  private int issuedQuantity;

  @Column(name = "per_user_limit", nullable = false)
  private int perUserLimit;

  @Column(name = "start_at", nullable = false)
  private LocalDateTime startAt;

  @Column(name = "end_at", nullable = false)
  private LocalDateTime endAt;

  @Column(name = "is_active", nullable = false)
  private boolean active;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private ShopCouponStatus status;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  @Column(name = "deleted_at")
  private LocalDateTime deletedAt;

  public ShopCouponEntity(Long id, UUID shopCouponUuid, Long couponId, UUID shopId,
      CouponType couponType, Integer unlockViewerCount, Integer totalQuantity,
      int issuedQuantity, int perUserLimit, LocalDateTime startAt, LocalDateTime endAt,
      boolean active, ShopCouponStatus status, LocalDateTime createdAt, LocalDateTime updatedAt,
      LocalDateTime deletedAt) {
    this.id = id;
    this.shopCouponUuid = shopCouponUuid;
    this.couponId = couponId;
    this.shopId = shopId;
    this.couponType = couponType;
    this.unlockViewerCount = unlockViewerCount;
    this.totalQuantity = totalQuantity;
    this.issuedQuantity = issuedQuantity;
    this.perUserLimit = perUserLimit;
    this.startAt = startAt;
    this.endAt = endAt;
    this.active = active;
    this.status = status;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
    this.deletedAt = deletedAt;
  }
}
