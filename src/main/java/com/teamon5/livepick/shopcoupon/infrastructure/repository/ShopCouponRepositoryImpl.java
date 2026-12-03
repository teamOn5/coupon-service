package com.teamon5.livepick.shopcoupon.infrastructure.repository;

import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.mapper.ShopCouponEntityMapper;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponJpaRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShopCouponRepositoryImpl implements ShopCouponRepository {

  private final ShopCouponJpaRepository shopCouponJpaRepository;

  @Override
  public ShopCoupon save(ShopCoupon shopCoupon) {
    return ShopCouponEntityMapper.toDomain(
        shopCouponJpaRepository.save(ShopCouponEntityMapper.toEntity(shopCoupon)));
  }

  @Override
  public Optional<ShopCoupon> findByShopCouponUuid(UUID shopCouponUuid) {
    return shopCouponJpaRepository.findByShopCouponUuid(shopCouponUuid)
        .map(ShopCouponEntityMapper::toDomain);
  }
}
