package com.teamon5.livepick.shopcoupon.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponCommandService;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ShopCouponCommandServiceImpl implements ShopCouponCommandService {

  private final ShopCouponRepository shopCouponRepository;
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

  @Override
  public void increaseIssuedQuantity(Long shopCouponId) {
    if (!shopCouponRepository.increaseIssuedQuantity(shopCouponId)) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_SOLD_OUT);
    }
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
