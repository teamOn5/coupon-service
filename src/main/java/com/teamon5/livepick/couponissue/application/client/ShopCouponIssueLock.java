package com.teamon5.livepick.couponissue.application.client;

import java.util.UUID;
import java.util.function.Supplier;

public interface ShopCouponIssueLock {

  <T> T executeWithLock(UUID shopCouponUuid, Supplier<T> action);
}
