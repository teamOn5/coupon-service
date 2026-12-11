package com.teamon5.livepick.couponusage.infrastructure.messaging;

import com.teamon5.livepick.couponusage.infrastructure.mysql.entity.CouponUsageOutboxEntity;
import com.teamon5.livepick.couponusage.infrastructure.mysql.repository.CouponUsageOutboxJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "outbox.relay", name = "enabled", matchIfMissing = true)
public class CouponUsageOutboxRelay {

  private final CouponUsageOutboxJpaRepository couponUsageOutboxJpaRepository;
  private final KafkaTemplate<String, String> kafkaTemplate;

  // 발행에 실패하면 거기서 멈추고 다음 주기에 같은 순서로 다시 보낸다. 순서가 뒤바뀌지 않게 한다.
  @Scheduled(fixedDelayString = "${outbox.relay.delay-ms:1000}")
  @Transactional
  public void publishPending() {
    List<CouponUsageOutboxEntity> pending =
        couponUsageOutboxJpaRepository.findTop100ByPublishedAtIsNullOrderByIdAsc();
    for (CouponUsageOutboxEntity event : pending) {
      try {
        kafkaTemplate.send(event.getTopic(), event.getMessageKey(), event.getPayload()).get();
        event.markPublished(LocalDateTime.now());
      } catch (Exception e) {
        log.warn("쿠폰 사용 outbox 발행 실패. outboxId={}", event.getId(), e);
        return;
      }
    }
  }
}
