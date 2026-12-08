package com.teamon5.livepick.shopcoupon.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventTopics;
import com.msa.common.event.coupon.CouponDeactivateReason;
import com.msa.common.event.coupon.CouponDeactivatedEvent;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;
import com.teamon5.livepick.coupon.application.service.CouponCommandService;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponUpdateCommand;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponOutboxRepository;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ShopCouponCommandServiceImpl implements ShopCouponCommandService {

  private final ShopCouponRepository shopCouponRepository;
  private final ShopCouponOutboxRepository shopCouponOutboxRepository;
  private final CouponCommandService couponCommandService;
  private final CouponQueryService couponQueryService;

  // 새 쿠폰과 발행을 한 트랜잭션으로 저장한다. 발행 검증이 실패하면 쿠폰 생성도 함께 롤백된다.
  @Override
  public ShopCouponDetailResult createShopCoupon(ShopCouponCreateCommand command) {
    validateCouponSource(command);
    Long couponId = command.couponUuid() == null
        ? createCouponId(command)
        : findSharedCouponId(command);
    ShopCoupon shopCoupon = shopCouponRepository.save(ShopCoupon.create(couponId,
        command.shopId(), command.couponType(), command.unlockViewerCount(),
        command.totalQuantity(), command.perUserLimit(), command.startAt(), command.endAt()));
    CouponResult coupon = couponQueryService.getCouponsByIds(List.of(couponId)).get(couponId);
    return ShopCouponDetailResult.of(shopCoupon, coupon);
  }

  // 발급 수량과 기간 규칙은 쿠폰 행을 잠근 뒤 검사해서, 동시에 들어오는 발급과 경합하지 않게 한다.
  @Override
  public ShopCouponDetailResult updateShopCoupon(UUID shopId, UUID shopCouponUuid,
      ShopCouponUpdateCommand command) {
    if (command.hasImmutableFields()) {
      throw new BusinessException(ShopCouponErrorCode.IMMUTABLE_FIELD_UPDATE);
    }
    ShopCoupon shopCoupon = findOwnedShopCouponForUpdate(shopId, shopCouponUuid);
    ShopCoupon updated = shopCouponRepository.save(shopCoupon.update(command.totalQuantity(),
        command.perUserLimit(), command.startAt(), command.endAt(), command.active(),
        LocalDateTime.now()));
    return ShopCouponDetailResult.of(updated, updateCouponDetails(updated, command));
  }

  // 삭제는 발행만 soft delete 한다. 쿠폰 정책은 다른 발행이 쓸 수 있어 남기고, 이미 받은 사용자 쿠폰은 그대로 쓸 수 있다.
  // 발행 취소 이벤트는 같은 트랜잭션에서 outbox에 남겨 삭제와 함께 커밋되거나 롤백되게 한다.
  @Override
  public void deleteShopCoupon(UUID shopId, UUID shopCouponUuid) {
    ShopCoupon shopCoupon = findOwnedShopCoupon(shopId, shopCouponUuid);
    if (!shopCouponRepository.softDelete(shopCoupon.getId(), LocalDateTime.now())) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND);
    }
    UUID couponUuid = findCoupon(shopCoupon).couponUuid();
    shopCouponOutboxRepository.save(EventTopics.COUPON_EVENTS, EventEnvelope.of(
        new CouponDeactivatedEvent(shopCoupon.getShopCouponUuid(), couponUuid,
            shopCoupon.getShopId(), shopCoupon.getCouponType().name(),
            CouponDeactivateReason.SELLER_DELETED)));
  }

  @Override
  public void increaseIssuedQuantity(Long shopCouponId) {
    if (!shopCouponRepository.increaseIssuedQuantity(shopCouponId)) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_SOLD_OUT);
    }
  }

  private CouponResult updateCouponDetails(ShopCoupon shopCoupon, ShopCouponUpdateCommand command) {
    if (!command.hasDetailChanges()) {
      return findCoupon(shopCoupon);
    }
    return couponCommandService.updateCoupon(new CouponUpdateCommand(
        findCoupon(shopCoupon).couponUuid(), command.couponName(), command.couponDescription(),
        null, null, null, null, null));
  }

  private ShopCoupon findOwnedShopCoupon(UUID shopId, UUID shopCouponUuid) {
    return checkOwned(shopId, shopCouponRepository.findByShopCouponUuid(shopCouponUuid));
  }

  private ShopCoupon findOwnedShopCouponForUpdate(UUID shopId, UUID shopCouponUuid) {
    return checkOwned(shopId, shopCouponRepository.findByShopCouponUuidForUpdate(shopCouponUuid));
  }

  private ShopCoupon checkOwned(UUID shopId, Optional<ShopCoupon> found) {
    ShopCoupon shopCoupon = found
        .filter(candidate -> !candidate.isDeleted())
        .orElseThrow(() -> new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND));
    if (!shopCoupon.belongsTo(shopId)) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN);
    }
    return shopCoupon;
  }

  private CouponResult findCoupon(ShopCoupon shopCoupon) {
    return couponQueryService.getCouponsByIds(List.of(shopCoupon.getCouponId()))
        .get(shopCoupon.getCouponId());
  }

  private void validateCouponSource(ShopCouponCreateCommand command) {
    boolean hasCouponId = command.couponUuid() != null;
    if (hasCouponId == command.hasDiscountCondition()) {
      throw new BusinessException(CommonErrorCode.INVALID_INPUT,
          "coupon_id와 할인 조건은 둘 중 하나만 보내야 합니다.");
    }
  }

  private Long createCouponId(ShopCouponCreateCommand command) {
    CouponResult coupon = couponCommandService.createCoupon(new CouponCreateCommand(
        command.couponName(), command.couponDescription(), command.discountType(),
        command.discountAmount(), command.discountRate(), command.maxDiscountAmount(),
        command.minimumOrderAmount()));
    return couponQueryService.getCouponId(coupon.couponUuid());
  }

  private Long findSharedCouponId(ShopCouponCreateCommand command) {
    Long couponId = couponQueryService.getCouponId(command.couponUuid());
    if (!shopCouponRepository.existsByShopIdAndCouponId(command.shopId(), couponId)) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN);
    }
    return couponId;
  }
}
