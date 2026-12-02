package com.teamon5.livepick.coupon.infrastructure.mysql.entity;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "coupon")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "coupon_id")
  private Long id;

  @Column(name = "coupon_uuid", nullable = false, unique = true, length = 36, updatable = false)
  private UUID couponUuid;

  @Column(name = "coupon_name", nullable = false, length = 100)
  private String name;

  @Column(name = "coupon_description", length = 500)
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(name = "discount_type", nullable = false, length = 20)
  private DiscountType discountType;

  @Column(name = "discount_amount", precision = 12, scale = 2)
  private BigDecimal discountAmount;

  @Column(name = "discount_rate", precision = 5, scale = 2)
  private BigDecimal discountRate;

  @Column(name = "max_discount_amount", precision = 12, scale = 2)
  private BigDecimal maxDiscountAmount;

  @Column(name = "minimum_order_amount", nullable = false, precision = 12, scale = 2)
  private BigDecimal minimumOrderAmount;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  public CouponEntity(Long id, UUID couponUuid, String name, String description,
      DiscountType discountType, BigDecimal discountAmount, BigDecimal discountRate,
      BigDecimal maxDiscountAmount, BigDecimal minimumOrderAmount, LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    this.id = id;
    this.couponUuid = couponUuid;
    this.name = name;
    this.description = description;
    this.discountType = discountType;
    this.discountAmount = discountAmount;
    this.discountRate = discountRate;
    this.maxDiscountAmount = maxDiscountAmount;
    this.minimumOrderAmount = minimumOrderAmount;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }
}
