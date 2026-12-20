package com.teamon5.livepick.couponissue.application.facade;

import org.springframework.boot.test.context.SpringBootTest;

// 재고 UPDATE를 마지막에 두는 순서(STOCK_LAST)에서도 기존 동시성 시나리오가 그대로 성립하는지 확인한다.
@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create",
    "coupon.claim.stock-update-order=STOCK_LAST"
})
class UserCouponClaimStockLastConcurrencyTest extends UserCouponClaimFacadeConcurrencyTest {
}
