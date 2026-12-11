package com.teamon5.livepick.couponusage.infrastructure.repository;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.teamon5.livepick.couponusage.domain.repository.CouponUsageOutboxRepository;
import com.teamon5.livepick.couponusage.infrastructure.mysql.entity.CouponUsageOutboxEntity;
import com.teamon5.livepick.couponusage.infrastructure.mysql.repository.CouponUsageOutboxJpaRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CouponUsageOutboxRepositoryImpl implements CouponUsageOutboxRepository {

  private final CouponUsageOutboxJpaRepository couponUsageOutboxJpaRepository;

  @Override
  public void save(String topic, EventEnvelope<?> envelope) {
    couponUsageOutboxJpaRepository.save(new CouponUsageOutboxEntity(topic, envelope.kafkaKey(),
        EventJson.toJson(envelope), LocalDateTime.now()));
  }
}
