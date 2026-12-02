package com.teamon5.livepick.coupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@ActiveProfiles("test")
@Testcontainers
class CouponCommandServiceConcurrencyTest {

  private static final int REQUEST_COUNT = 50;

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.0");

  @Autowired
  private CouponCommandService couponCommandService;

  @Autowired
  private CouponJpaRepository couponJpaRepository;

  @AfterEach
  void tearDown() {
    couponJpaRepository.deleteAllInBatch();
  }

  @Test
  void 같은_내용의_쿠폰을_동시에_생성해도_요청이_누락_없이_모두_저장된다() throws Exception {
    CouponCreateCommand command = new CouponCreateCommand("동시 생성 쿠폰", null,
        DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO);
    ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT);
    CountDownLatch ready = new CountDownLatch(REQUEST_COUNT);
    CountDownLatch start = new CountDownLatch(1);
    List<Future<CouponResult>> futures = new ArrayList<>();
    List<UUID> returnedUuids = new ArrayList<>();

    try {
      for (int i = 0; i < REQUEST_COUNT; i++) {
        futures.add(executor.submit(() -> {
          ready.countDown();
          start.await();
          return couponCommandService.createCoupon(command);
        }));
      }
      assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
      start.countDown();

      for (Future<CouponResult> future : futures) {
        returnedUuids.add(future.get(30, TimeUnit.SECONDS).couponUuid());
      }
    } finally {
      executor.shutdownNow();
    }

    List<CouponEntity> saved = couponJpaRepository.findAll();
    assertThat(saved).hasSize(REQUEST_COUNT);
    assertThat(saved).extracting(CouponEntity::getCouponUuid)
        .doesNotHaveDuplicates()
        .containsExactlyInAnyOrderElementsOf(returnedUuids);
  }
}
