package com.teamon5.livepick.coupon.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CouponCommandServiceImpl implements CouponCommandService {

  private final CouponRepository couponRepository;
  // private final CouponEventProducer couponEventProducer;

  @Override
  public CouponResult createCoupon(CouponCreateCommand command) {
    Coupon coupon = Coupon.create(command.name(), command.description(), command.discountType(),
        command.discountAmount(), command.discountRate(), command.maxDiscountAmount(),
        command.minimumOrderAmount());
    return CouponResult.from(couponRepository.save(coupon));
  }

  @Override
  public CouponResult updateCoupon(CouponUpdateCommand command) {
    validateUpdate(command);
    if (command.hasDetailChanges()) {
      updateDetails(command);
    }
    if (command.hasDiscountChange()) {
      updateDiscount(command);
    }
    CouponResult result = CouponResult.from(findCoupon(command.couponUuid()));
    // common-event 도입 후 coupon.updated 발행. 커밋 뒤에 보내야 롤백된 변경이 전파되지 않는다.
    // couponEventProducer.publishUpdated(result);
    return result;
  }

  private void validateUpdate(CouponUpdateCommand command) {
    Coupon.validateDetailsUpdate(command.name(), command.description(),
        command.minimumOrderAmount());
    if (command.hasDiscountChange()) {
      Coupon.validateDiscountUpdate(command.discountType(), command.discountAmount(),
          command.discountRate(), command.maxDiscountAmount());
    }
  }

  private void updateDetails(CouponUpdateCommand command) {
    if (!couponRepository.updateDetails(command.couponUuid(), command.name(),
        command.description(), command.minimumOrderAmount())) {
      throw notFound(command.couponUuid());
    }
  }

  private void updateDiscount(CouponUpdateCommand command) {
    if (!couponRepository.updateDiscount(command.couponUuid(), command.discountType(),
        command.discountAmount(), command.discountRate(), command.maxDiscountAmount())) {
      throw notFound(command.couponUuid());
    }
  }

  private Coupon findCoupon(UUID couponUuid) {
    return couponRepository.findByCouponUuid(couponUuid)
        .orElseThrow(() -> notFound(couponUuid));
  }

  private BusinessException notFound(UUID couponUuid) {
    return new BusinessException(CouponErrorCode.COUPON_NOT_FOUND, "couponUuid=" + couponUuid);
  }
}
