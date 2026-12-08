package com.teamon5.livepick.shopcoupon.application.facade;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.type.ShopRole;
import com.teamon5.livepick.shopcoupon.application.client.ShopAuthorizationClient;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponUpdateCommand;
import com.teamon5.livepick.shopcoupon.application.service.ShopCouponCommandService;
import java.util.Optional;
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

  public ShopCouponDetailResult updateShopCoupon(UUID userId, UUID shopId, UUID shopCouponUuid,
      ShopCouponUpdateCommand command) {
    validateShopAdmin(shopId, userId);
    return shopCouponCommandService.updateShopCoupon(shopId, shopCouponUuid, command);
  }

  public void deleteShopCoupon(UUID userId, UUID shopId, UUID shopCouponUuid) {
    validateShopOwner(shopId, userId);
    shopCouponCommandService.deleteShopCoupon(shopId, shopCouponUuid);
  }

  // 권한 확인은 외부 호출이므로 트랜잭션 밖, 흐름의 맨 앞에서 한다.
  private void validateShopAdmin(UUID shopId, UUID userId) {
    if (findShopRole(shopId, userId).isEmpty()) {
      throw new BusinessException(CommonErrorCode.FORBIDDEN);
    }
  }

  // 삭제는 오너만 할 수 있다.
  private void validateShopOwner(UUID shopId, UUID userId) {
    if (findShopRole(shopId, userId).filter(ShopRole.OWNER::equals).isEmpty()) {
      throw new BusinessException(CommonErrorCode.FORBIDDEN);
    }
  }

  private Optional<ShopRole> findShopRole(UUID shopId, UUID userId) {
    return shopAuthorizationClient.findShopRole(shopId, userId);
  }
}
