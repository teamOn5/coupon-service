package com.teamon5.livepick.coupon.application.service;

import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CouponCommandServiceImpl implements CouponCommandService {

  private final CouponRepository couponRepository;

  @Override
  public CouponResult createCoupon(CouponCreateCommand command) {
    Coupon coupon = Coupon.create(command.name(), command.description(), command.discountType(),
        command.discountAmount(), command.discountRate(), command.maxDiscountAmount(),
        command.minimumOrderAmount());
    return CouponResult.from(couponRepository.save(coupon));
  }
}
