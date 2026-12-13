package com.teamon5.livepick.couponissue.infrastructure.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;
import com.teamon5.livepick.couponissue.infrastructure.mysql.mapper.UserCouponEntityMapper;
import com.teamon5.livepick.couponissue.infrastructure.mysql.repository.UserCouponEntitySpecifications;
import com.teamon5.livepick.couponissue.infrastructure.mysql.repository.UserCouponJpaRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserCouponRepositoryImpl implements UserCouponRepository {

  private static final Sort LATEST_ISSUED_FIRST =
      Sort.by(Sort.Order.desc("issuedAt"), Sort.Order.desc("id"));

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
  public Optional<UserCoupon> findByIssueRequestId(UUID issueRequestId) {
    return userCouponJpaRepository.findByIssueRequestId(issueRequestId)
        .map(UserCouponEntityMapper::toDomain);
  }

  @Override
  public Optional<UserCoupon> findForUpdateByUserCouponUuid(UUID userCouponUuid) {
    return userCouponJpaRepository.findForUpdateByUserCouponUuid(userCouponUuid)
        .map(UserCouponEntityMapper::toDomain);
  }

  @Override
  public List<UserCoupon> findForUpdateByOrderId(UUID orderId) {
    return userCouponJpaRepository.findForUpdateByOrderId(orderId).stream()
        .map(UserCouponEntityMapper::toDomain)
        .toList();
  }

  @Override
  public List<UserCoupon> findReservedBefore(LocalDateTime reservedAt) {
    return userCouponJpaRepository.findByStatusAndReservedAtBefore(UserCouponStatus.RESERVED,
            reservedAt)
        .stream()
        .map(UserCouponEntityMapper::toDomain)
        .toList();
  }

  @Override
  public List<Long> findIssuedShopCouponIds(UUID userId, Collection<Long> shopCouponIds) {
    return userCouponJpaRepository.findShopCouponIdsByUserId(userId, shopCouponIds);
  }

  @Override
  public long countByShopCouponIdAndUserId(Long shopCouponId, UUID userId) {
    return userCouponJpaRepository.countByShopCouponIdAndUserId(shopCouponId, userId);
  }

  @Override
  public PageResult<UserCoupon> searchByUser(UUID userId, UUID shopId, UserCouponStatus status,
      LocalDateTime now, int page, int size) {
    Page<UserCouponEntity> entities = userCouponJpaRepository.findAll(
        UserCouponEntitySpecifications.searchByUser(userId, shopId, status, now),
        PageRequest.of(page, size, LATEST_ISSUED_FIRST));
    List<UserCoupon> userCoupons = entities.getContent().stream()
        .map(UserCouponEntityMapper::toDomain)
        .toList();
    return PageResult.of(userCoupons, page, size, entities.getTotalElements());
  }
}
