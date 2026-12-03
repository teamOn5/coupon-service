package com.teamon5.livepick.couponissue.infrastructure.repository;

import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import com.teamon5.livepick.couponissue.infrastructure.mysql.mapper.UserCouponEntityMapper;
import com.teamon5.livepick.couponissue.infrastructure.mysql.repository.UserCouponJpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserCouponRepositoryImpl implements UserCouponRepository {

  private final UserCouponJpaRepository userCouponJpaRepository;

  @Override
  public UserCoupon save(UserCoupon userCoupon) {
    return UserCouponEntityMapper.toDomain(
        userCouponJpaRepository.save(UserCouponEntityMapper.toEntity(userCoupon)));
  }

  @Override
  public Optional<UserCoupon> findByUserCouponUuid(UUID userCouponUuid) {
    return userCouponJpaRepository.findByUserCouponUuid(userCouponUuid)
        .map(UserCouponEntityMapper::toDomain);
  }

  @Override
  public List<Long> findIssuedShopCouponIds(UUID userId, Collection<Long> shopCouponIds) {
    return userCouponJpaRepository.findShopCouponIdsByUserId(userId, shopCouponIds);
  }
}
