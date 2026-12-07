package com.teamon5.livepick.shopcoupon.infrastructure.client;

import com.msa.common.core.type.ShopRole;
import com.teamon5.livepick.shopcoupon.application.client.ShopAuthorizationClient;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("local")
public class LocalShopAuthorizationClient implements ShopAuthorizationClient {

  @Override
  public Optional<ShopRole> findShopRole(UUID shopId, UUID userId) {
    return Optional.of(ShopRole.OWNER);
  }
}
