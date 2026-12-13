package com.teamon5.livepick.coupon.infrastructure.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import com.teamon5.livepick.coupon.infrastructure.mysql.mapper.CouponEntityMapper;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponEntitySpecifications;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import java.math.BigDecimal;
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
public class CouponRepositoryImpl implements CouponRepository {

  private static final Sort LATEST_FIRST =
      Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

  private final CouponJpaRepository couponJpaRepository;

  @Override
  public Coupon save(Coupon coupon) {
    return CouponEntityMapper.toDomain(
        couponJpaRepository.save(CouponEntityMapper.toEntity(coupon)));
  }

  @Override
  public Optional<Coupon> findByCouponUuid(UUID couponUuid) {
    return couponJpaRepository.findByCouponUuid(couponUuid).map(CouponEntityMapper::toDomain);
  }

  @Override
  public List<Coupon> findAllByIds(Collection<Long> ids) {
    return couponJpaRepository.findAllById(ids).stream()
        .map(CouponEntityMapper::toDomain)
        .toList();
  }

  @Override
  public List<Coupon> findAllByNameKeyword(String keyword) {
    return couponJpaRepository.findAll(CouponEntitySpecifications.search(null, null, keyword))
        .stream()
        .map(CouponEntityMapper::toDomain)
        .toList();
  }

  @Override
  public PageResult<Coupon> search(List<UUID> couponUuids, DiscountType discountType,
      String keyword, int page, int size) {
    Page<CouponEntity> entities = couponJpaRepository.findAll(
        CouponEntitySpecifications.search(couponUuids, discountType, keyword),
        PageRequest.of(page, size, LATEST_FIRST));
    List<Coupon> coupons = entities.getContent().stream()
        .map(CouponEntityMapper::toDomain)
        .toList();
    return PageResult.of(coupons, page, size, entities.getTotalElements());
  }

  @Override
  public boolean updateDetails(UUID couponUuid, String name, String description,
      BigDecimal minimumOrderAmount) {
    return couponJpaRepository.updateDetails(couponUuid, name, description, minimumOrderAmount,
        LocalDateTime.now()) > 0;
  }

  @Override
  public boolean updateDiscount(UUID couponUuid, DiscountType discountType,
      BigDecimal discountAmount, BigDecimal discountRate, BigDecimal maxDiscountAmount) {
    return couponJpaRepository.updateDiscount(couponUuid, discountType, discountAmount,
        discountRate, maxDiscountAmount, LocalDateTime.now()) > 0;
  }
}
