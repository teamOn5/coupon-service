package com.teamon5.livepick.couponusage.infrastructure.messaging;

import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.msa.common.event.order.AppliedCoupon;
import com.msa.common.event.order.OrderEventType;
import com.msa.common.event.order.OrderPaidEvent;
import com.teamon5.livepick.couponusage.application.service.UserCouponUsageService;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderPaidEventConsumer {

  private final UserCouponUsageService userCouponUsageService;

  @KafkaListener(topics = EventTopics.ORDER_EVENTS)
  public void consume(String message) {
    if (!OrderEventType.PAID.equals(EventJson.readEventType(message))) {
      return;
    }
    OrderPaidEvent event = EventJson.fromJson(message, OrderPaidEvent.class).payload();
    UUID orderId = UUID.fromString(event.orderUuid());
    LocalDateTime paidAt = LocalDateTime.ofInstant(event.paidAt(), ZoneId.systemDefault());
    for (AppliedCoupon coupon : event.coupons()) {
      userCouponUsageService.markUsed(UUID.fromString(coupon.issuedCouponUuid()), orderId,
          paidAt);
    }
  }
}
