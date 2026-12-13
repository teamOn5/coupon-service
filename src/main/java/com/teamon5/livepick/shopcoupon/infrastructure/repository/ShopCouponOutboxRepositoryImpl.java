package com.teamon5.livepick.shopcoupon.infrastructure.repository;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponOutboxRepository;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponOutboxEntity;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponOutboxJpaRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShopCouponOutboxRepositoryImpl implements ShopCouponOutboxRepository {

  private final ShopCouponOutboxJpaRepository shopCouponOutboxJpaRepository;

  @Override
  public void save(String topic, EventEnvelope<?> envelope) {
    shopCouponOutboxJpaRepository.save(new ShopCouponOutboxEntity(topic, envelope.kafkaKey(),
        EventJson.toJson(envelope), LocalDateTime.now()));
  }
}
