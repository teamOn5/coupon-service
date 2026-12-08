package com.teamon5.livepick.shopcoupon.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopCouponCommandServiceImpl implements ShopCouponCommandService {

  private final ShopCouponRepository shopCouponRepository;

  @Override
  @Transactional
  public void increaseIssuedQuantity(Long shopCouponId) {
    if (!shopCouponRepository.increaseIssuedQuantity(shopCouponId)) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_SOLD_OUT);
    }
  }
}
