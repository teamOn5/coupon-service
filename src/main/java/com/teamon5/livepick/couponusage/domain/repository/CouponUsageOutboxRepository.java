package com.teamon5.livepick.couponusage.domain.repository;

import com.msa.common.event.EventEnvelope;

public interface CouponUsageOutboxRepository {

  void save(String topic, EventEnvelope<?> envelope);
}
