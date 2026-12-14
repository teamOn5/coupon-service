package com.teamon5.livepick.shopcoupon.infrastructure.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.type.ShopRole;
import feign.FeignException;
import feign.Request;
import feign.Response;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class ShopAuthorizationFeignAdapterTest {

  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final UUID USER_ID = UUID.randomUUID();

  private final ShopPermissionFeignClient feignClient = mock(ShopPermissionFeignClient.class);
  private final ShopAuthorizationFeignAdapter adapter =
      new ShopAuthorizationFeignAdapter(feignClient);

  @Test
  void 응답의_쇼핑몰_역할을_반환한다() {
    when(feignClient.getPermission(SHOP_ID, USER_ID))
        .thenReturn(ResponseEntity.ok(new ShopPermissionResponse(ShopRole.OWNER)));

    assertThat(adapter.findShopRole(SHOP_ID, USER_ID)).contains(ShopRole.OWNER);
  }

  @Test
  void 쇼핑몰_관리자가_아니면_403_404는_역할이_없다() {
    when(feignClient.getPermission(SHOP_ID, USER_ID)).thenThrow(error(403));
    assertThat(adapter.findShopRole(SHOP_ID, USER_ID)).isEmpty();

    when(feignClient.getPermission(SHOP_ID, USER_ID)).thenThrow(error(404));
    assertThat(adapter.findShopRole(SHOP_ID, USER_ID)).isEmpty();
  }

  @Test
  void 그_외_오류는_외부_서비스_오류로_던진다() {
    when(feignClient.getPermission(SHOP_ID, USER_ID)).thenThrow(error(500));

    assertThatThrownBy(() -> adapter.findShopRole(SHOP_ID, USER_ID))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode").isEqualTo(CommonErrorCode.EXTERNAL_SERVICE_ERROR);
  }

  private FeignException error(int status) {
    Request request = Request.create(Request.HttpMethod.GET, "/permissions", Map.of(), null,
        StandardCharsets.UTF_8, null);
    return FeignException.errorStatus("ShopPermissionFeignClient#getPermission",
        Response.builder().status(status).reason("error").request(request).headers(Map.of())
            .build());
  }
}
