package com.teamon5.livepick.shopcoupon.infrastructure.client;

import com.msa.common.web.response.ApiResponse;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "shop-service")
public interface ShopPermissionFeignClient {

  @GetMapping("/api/v1/internal/shops/{shopUuid}/admins/{shopAdminId}/permissions")
  ApiResponse<ShopPermissionResponse> getPermissions(@PathVariable("shopUuid") UUID shopUuid,
      @PathVariable("shopAdminId") UUID shopAdminId,
      @RequestHeader("X-User-Id") UUID userId);
}
