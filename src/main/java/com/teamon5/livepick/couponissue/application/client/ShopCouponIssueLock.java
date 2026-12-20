package com.teamon5.livepick.couponissue.application.client;

import java.util.function.Supplier;

public interface ShopCouponIssueLock {

  <T> T executeWithLock(String lockKey, Supplier<T> action);
}
