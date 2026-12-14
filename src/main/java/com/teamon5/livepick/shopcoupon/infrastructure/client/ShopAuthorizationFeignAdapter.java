package com.teamon5.livepick.shopcoupon.infrastructure.client;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.type.ShopRole;
import com.teamon5.livepick.shopcoupon.application.client.ShopAuthorizationClient;
import feign.FeignException;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!local")
@RequiredArgsConstructor
public class ShopAuthorizationFeignAdapter implements ShopAuthorizationClient {

  private final ShopPermissionFeignClient shopPermissionFeignClient;

  @Override
  public Optional<ShopRole> findShopRole(UUID shopId, UUID userId) {
    try {
      return Optional.ofNullable(shopPermissionFeignClient.getPermission(shopId, userId).getBody())
          .map(ShopPermissionResponse::shopRole);
    } catch (FeignException.NotFound | FeignException.Forbidden e) {
      // 쇼핑몰 관리자가 아니면 shop-service가 역할 대신 403·404로 응답한다.
      return Optional.empty();
    } catch (FeignException e) {
      throw new BusinessException(CommonErrorCode.EXTERNAL_SERVICE_ERROR, e);
    }
  }
}
