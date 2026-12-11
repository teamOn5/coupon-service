package com.teamon5.livepick.couponusage.infrastructure.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.order.AppliedCoupon;
import com.msa.common.event.order.OrderCanceledEvent;
import com.msa.common.event.order.OrderEventType;
import com.msa.common.event.order.OrderPaidEvent;
import com.teamon5.livepick.couponusage.application.service.UserCouponUsageService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderEventConsumerTest {

  private static final UUID ORDER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final Instant PAID_AT = Instant.parse("2026-12-20T03:00:00Z");
  private static final Instant CANCELED_AT = Instant.parse("2026-12-20T04:00:00Z");

  private final UserCouponUsageService userCouponUsageService =
      mock(UserCouponUsageService.class);
  private final OrderEventConsumer consumer = new OrderEventConsumer(userCouponUsageService);

  @Test
  void 결제_완료_이벤트는_주문_단위로_사용_완료를_처리한다() {
    consumer.consume(paidMessage(OrderEventType.PAID));

    verify(userCouponUsageService).markUsedByOrder(ORDER_ID,
        LocalDateTime.ofInstant(PAID_AT, ZoneId.systemDefault()));
  }

  @Test
  void 주문_취소_이벤트는_주문_단위로_예약을_해제한다() {
    consumer.consume(canceledMessage());

    verify(userCouponUsageService).releaseByOrder(ORDER_ID,
        LocalDateTime.ofInstant(CANCELED_AT, ZoneId.systemDefault()));
  }

  @Test
  void 결제_완료와_취소가_아닌_이벤트는_무시한다() {
    consumer.consume(paidMessage(OrderEventType.CREATED));

    verify(userCouponUsageService, never()).markUsedByOrder(any(), any());
    verify(userCouponUsageService, never()).releaseByOrder(any(), any());
  }

  private String paidMessage(String eventType) {
    OrderPaidEvent payload = new OrderPaidEvent(ORDER_ID.toString(), "ORD-1",
        UUID.randomUUID().toString(), "PAY-1", 49900L, List.of(),
        List.of(new AppliedCoupon(UUID.randomUUID().toString(), UUID.randomUUID().toString(),
            SHOP_ID.toString(), 3000L)),
        PAID_AT);
    return EventJson.toJson(EventEnvelope.of(payload))
        .replace(OrderEventType.PAID, eventType);
  }

  private String canceledMessage() {
    OrderCanceledEvent payload = new OrderCanceledEvent(ORDER_ID.toString(), "ORD-1",
        UUID.randomUUID().toString(), "USER", true, List.of(),
        List.of(new AppliedCoupon(UUID.randomUUID().toString(), UUID.randomUUID().toString(),
            SHOP_ID.toString(), 3000L)),
        49900L, "단순 변심", UUID.randomUUID().toString(), CANCELED_AT);
    return EventJson.toJson(EventEnvelope.of(payload));
  }
}
