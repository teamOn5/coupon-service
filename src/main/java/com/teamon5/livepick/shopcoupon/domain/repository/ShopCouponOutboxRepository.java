package com.teamon5.livepick.shopcoupon.domain.repository;

import com.msa.common.event.EventEnvelope;

public interface ShopCouponOutboxRepository {

  void save(String topic, EventEnvelope<?> envelope);
}
