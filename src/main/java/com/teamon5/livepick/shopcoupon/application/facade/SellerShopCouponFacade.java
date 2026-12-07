package com.teamon5.livepick.shopcoupon.application.facade;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.shopcoupon.application.client.ShopAuthorizationClient;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponCommandService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SellerShopCouponFacade {

  private final ShopAuthorizationClient shopAuthorizationClient;
  private final ShopCouponCommandService shopCouponCommandService;

  public ShopCouponDetailResult createShopCoupon(UUID userId, ShopCouponCreateCommand command) {
    validateShopAdmin(command.shopId(), userId);
    return shopCouponCommandService.createShopCoupon(command);
  }

  // 권한 확인은 외부 호출이므로 트랜잭션 밖, 흐름의 맨 앞에서 한다.
  private void validateShopAdmin(UUID shopId, UUID userId) {
    if (shopAuthorizationClient.findShopRole(shopId, userId).isEmpty()) {
      throw new BusinessException(CommonErrorCode.FORBIDDEN);
    }
  }
}
