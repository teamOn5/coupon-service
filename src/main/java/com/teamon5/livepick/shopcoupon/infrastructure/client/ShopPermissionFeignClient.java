package com.teamon5.livepick.shopcoupon.infrastructure.client;

import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "shop-service")
public interface ShopPermissionFeignClient {

  @GetMapping("/api/v1/internal/shops/{shopUuid}/admins/{shopAdminId}/permissions")
  ResponseEntity<ShopPermissionResponse> getPermissions(@PathVariable("shopUuid") UUID shopUuid,
      @PathVariable("shopAdminId") UUID shopAdminId,
      @RequestHeader("X-User-Id") UUID userId);
}
