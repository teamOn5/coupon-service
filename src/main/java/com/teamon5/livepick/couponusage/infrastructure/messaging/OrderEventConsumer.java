package com.teamon5.livepick.couponusage.infrastructure.messaging;

import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.msa.common.event.order.OrderCanceledEvent;
import com.msa.common.event.order.OrderEventType;
import com.msa.common.event.order.OrderPaidEvent;
import com.teamon5.livepick.couponusage.application.service.UserCouponUsageService;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// 같은 토픽과 그룹에 리스너를 여러 개 두면 메시지가 리스너들에 나뉘어 일부가 유실된다.
// 주문 이벤트 리스너는 이 클래스 하나만 두고 이벤트 타입으로 나눈다.
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

  private final UserCouponUsageService userCouponUsageService;

  @KafkaListener(topics = EventTopics.ORDER_EVENTS)
  public void consume(String message) {
    String eventType = EventJson.readEventType(message);
    if (OrderEventType.PAID.equals(eventType)) {
      markUsed(message);
    } else if (OrderEventType.CANCELED.equals(eventType)) {
      release(message);
    }
  }

  private void markUsed(String message) {
    OrderPaidEvent event = EventJson.fromJson(message, OrderPaidEvent.class).payload();
    LocalDateTime paidAt = LocalDateTime.ofInstant(event.paidAt(), ZoneId.systemDefault());
    userCouponUsageService.markUsedByOrder(UUID.fromString(event.orderUuid()), paidAt);
  }

  private void release(String message) {
    OrderCanceledEvent event = EventJson.fromJson(message, OrderCanceledEvent.class).payload();
    LocalDateTime canceledAt =
        LocalDateTime.ofInstant(event.canceledAt(), ZoneId.systemDefault());
    userCouponUsageService.releaseByOrder(UUID.fromString(event.orderUuid()), canceledAt);
  }
}
