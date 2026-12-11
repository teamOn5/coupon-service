package com.teamon5.livepick.couponusage.infrastructure.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "coupon_usage_outbox", indexes = @Index(name = "idx_coupon_usage_outbox_published",
    columnList = "published_at, outbox_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponUsageOutboxEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "outbox_id")
  private Long id;

  @Column(name = "topic", nullable = false, length = 100, updatable = false)
  private String topic;

  @Column(name = "message_key", nullable = false, length = 36, updatable = false)
  private String messageKey;

  @Column(name = "payload", nullable = false, columnDefinition = "TEXT", updatable = false)
  private String payload;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "published_at")
  private LocalDateTime publishedAt;

  public CouponUsageOutboxEntity(String topic, String messageKey, String payload,
      LocalDateTime createdAt) {
    this.topic = topic;
    this.messageKey = messageKey;
    this.payload = payload;
    this.createdAt = createdAt;
  }

  public void markPublished(LocalDateTime publishedAt) {
    this.publishedAt = publishedAt;
  }
}
