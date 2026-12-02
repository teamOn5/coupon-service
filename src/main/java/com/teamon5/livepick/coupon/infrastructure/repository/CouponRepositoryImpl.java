package com.teamon5.livepick.coupon.infrastructure.repository;

import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import com.teamon5.livepick.coupon.infrastructure.mysql.mapper.CouponEntityMapper;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CouponRepositoryImpl implements CouponRepository {

  private final CouponJpaRepository couponJpaRepository;

  @Override
  public void save(Coupon coupon) {
    couponJpaRepository.save(CouponEntityMapper.toEntity(coupon));
  }

  @Override
  public Optional<Coupon> findByCouponUuid(UUID couponUuid) {
    return couponJpaRepository.findByCouponUuid(couponUuid).map(CouponEntityMapper::toDomain);
  }
}
