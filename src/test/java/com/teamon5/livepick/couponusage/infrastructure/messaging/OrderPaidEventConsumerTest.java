package com.teamon5.livepick.couponusage.infrastructure.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.order.AppliedCoupon;
import com.msa.common.event.order.OrderEventType;
import com.msa.common.event.order.OrderPaidEvent;
import com.teamon5.livepick.couponusage.application.service.UserCouponUsageService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderPaidEventConsumerTest {

  private static final UUID ORDER_ID = UUID.randomUUID();
  private static final UUID USER_COUPON_ID = UUID.randomUUID();
  private static final Instant PAID_AT = Instant.parse("2026-12-20T03:00:00Z");

  private final UserCouponUsageService userCouponUsageService =
      mock(UserCouponUsageService.class);
  private final OrderPaidEventConsumer consumer =
      new OrderPaidEventConsumer(userCouponUsageService);

  @Test
  void 결제_완료_이벤트의_적용_쿠폰마다_사용_완료를_처리한다() {
    String message = paidMessage(OrderEventType.PAID);

    consumer.consume(message);

    verify(userCouponUsageService).markUsed(USER_COUPON_ID, ORDER_ID,
        LocalDateTime.ofInstant(PAID_AT, ZoneId.systemDefault()));
  }

  @Test
  void 결제_완료가_아닌_이벤트는_무시한다() {
    String message = paidMessage(OrderEventType.CREATED);

    consumer.consume(message);

    verify(userCouponUsageService, never()).markUsed(any(), any(), any());
  }

  private String paidMessage(String eventType) {
    OrderPaidEvent payload = new OrderPaidEvent(ORDER_ID.toString(), "ORD-1",
        UUID.randomUUID().toString(), "PAY-1", 49900L, List.of(),
        List.of(new AppliedCoupon(USER_COUPON_ID.toString(), UUID.randomUUID().toString(),
            UUID.randomUUID().toString(), 3000L)),
        PAID_AT);
    return EventJson.toJson(EventEnvelope.of(payload))
        .replace(OrderEventType.PAID, eventType);
  }
}
