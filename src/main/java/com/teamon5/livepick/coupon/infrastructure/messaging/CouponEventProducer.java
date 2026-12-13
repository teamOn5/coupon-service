package com.teamon5.livepick.coupon.infrastructure.messaging;

// common-event가 나오면 CouponUpdatedEvent를 공통 이벤트 객체로 바꿔 주석을 해제한다.
//
// import com.teamon5.livepick.coupon.application.dto.CouponResult;
// import lombok.RequiredArgsConstructor;
// import org.springframework.kafka.core.KafkaTemplate;
// import org.springframework.stereotype.Component;
// import tools.jackson.databind.json.JsonMapper;
//
// @Component
// @RequiredArgsConstructor
// public class CouponEventProducer {
//
//   private static final String COUPON_UPDATED_TOPIC = "coupon.updated";
//
//   private final KafkaTemplate<String, String> kafkaTemplate;
//   private final JsonMapper jsonMapper;
//
//   public void publishUpdated(CouponResult coupon) {
//     String payload = jsonMapper.writeValueAsString(CouponUpdatedEvent.from(coupon));
//     kafkaTemplate.send(COUPON_UPDATED_TOPIC, coupon.couponUuid().toString(), payload);
//   }
// }
