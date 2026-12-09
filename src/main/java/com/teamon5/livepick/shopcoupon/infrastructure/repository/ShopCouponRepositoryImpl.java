package com.teamon5.livepick.shopcoupon.infrastructure.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.mapper.ShopCouponEntityMapper;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponEntitySpecifications;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShopCouponRepositoryImpl implements ShopCouponRepository {

  private static final Sort LATEST_FIRST =
      Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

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

  @Override
  public Optional<ShopCoupon> findByShopCouponUuidForUpdate(UUID shopCouponUuid) {
    return shopCouponJpaRepository.findByShopCouponUuidForUpdate(shopCouponUuid)
        .map(ShopCouponEntityMapper::toDomain);
  }

  @Override
  public PageResult<ShopCoupon> searchByShop(UUID shopId, CouponType couponType,
      ShopCouponStatus status, int page, int size) {
    return toPage(ShopCouponEntitySpecifications.searchByShop(shopId, couponType, status),
        page, size);
  }

  @Override
  public PageResult<ShopCoupon> searchAll(UUID shopId, CouponType couponType,
      ShopCouponStatus status, List<Long> couponIds, boolean includeDeleted, int page, int size) {
    return toPage(ShopCouponEntitySpecifications.searchAll(shopId, couponType, status, couponIds,
        includeDeleted), page, size);
  }

  private PageResult<ShopCoupon> toPage(Specification<ShopCouponEntity> specification, int page,
      int size) {
    Page<ShopCouponEntity> entities = shopCouponJpaRepository.findAll(specification,
        PageRequest.of(page, size, LATEST_FIRST));
    List<ShopCoupon> shopCoupons = entities.getContent().stream()
        .map(ShopCouponEntityMapper::toDomain)
        .toList();
    return PageResult.of(shopCoupons, page, size, entities.getTotalElements());
  }

  @Override
  public List<ShopCoupon> findActiveByShop(UUID shopId, CouponType couponType,
      ShopCouponStatus status) {
    return shopCouponJpaRepository
        .findAllByShopIdAndCouponTypeAndStatusAndActiveTrueAndDeletedAtIsNull(shopId, couponType,
            status, LATEST_FIRST)
        .stream()
        .map(ShopCouponEntityMapper::toDomain)
        .toList();
  }

  @Override
  public boolean existsByShopIdAndCouponId(UUID shopId, Long couponId) {
    return shopCouponJpaRepository.existsByShopIdAndCouponId(shopId, couponId);
  }

  @Override
  public boolean increaseIssuedQuantity(Long shopCouponId) {
    return shopCouponJpaRepository.increaseIssuedQuantity(shopCouponId) == 1;
  }

  @Override
  public boolean softDelete(Long shopCouponId, LocalDateTime deletedAt) {
    return shopCouponJpaRepository.softDelete(shopCouponId, deletedAt) == 1;
  }
}
