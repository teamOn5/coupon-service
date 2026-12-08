package com.teamon5.livepick.shopcoupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponUpdateCommand;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.entity.ShopCouponEntity;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponJpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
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
class ShopCouponCommandServiceConcurrencyTest {

  private static final int REQUEST_COUNT = 50;
  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 0, 0);
  private static final LocalDateTime END = LocalDateTime.of(2026, 12, 31, 14, 59);
  private static final UUID SHOP_ID = UUID.randomUUID();

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.0");

  @Autowired
  private ShopCouponCommandService shopCouponCommandService;

  @Autowired
  private ShopCouponJpaRepository shopCouponJpaRepository;

  @Autowired
  private CouponJpaRepository couponJpaRepository;

  @AfterEach
  void tearDown() {
    shopCouponJpaRepository.deleteAllInBatch();
    couponJpaRepository.deleteAllInBatch();
  }

  @Test
  void 같은_내용의_새_쿠폰을_동시에_발행해도_요청이_누락_없이_모두_저장된다() throws Exception {
    List<ShopCouponDetailResult> results = runConcurrently(i -> () ->
        shopCouponCommandService.createShopCoupon(newCouponCommand()));

    List<ShopCouponEntity> saved = shopCouponJpaRepository.findAll();
    assertThat(saved).hasSize(REQUEST_COUNT);
    assertThat(saved).extracting(ShopCouponEntity::getShopCouponUuid)
        .doesNotHaveDuplicates()
        .containsExactlyInAnyOrderElementsOf(
            results.stream().map(ShopCouponDetailResult::shopCouponUuid).toList());
    assertThat(couponJpaRepository.findAll()).hasSize(REQUEST_COUNT);
  }

  @Test
  void 같은_쿠폰을_같은_쇼핑몰에_동시에_다시_발행해도_요청이_누락_없이_모두_저장된다() throws Exception {
    ShopCouponDetailResult base = shopCouponCommandService.createShopCoupon(newCouponCommand());
    UUID couponUuid = base.coupon().couponUuid();

    runConcurrently(i -> () ->
        shopCouponCommandService.createShopCoupon(reissueCommand(couponUuid)));

    List<ShopCouponEntity> saved = shopCouponJpaRepository.findAll();
    assertThat(saved).hasSize(REQUEST_COUNT + 1);
    assertThat(saved).extracting(ShopCouponEntity::getCouponId).containsOnly(
        saved.get(0).getCouponId());
    assertThat(couponJpaRepository.findAll()).hasSize(1);
  }

  @Test
  void 발급_수량을_줄이는_요청이_동시_발급과_겹쳐도_발급_수량이_총_수량을_넘지_않는다() throws Exception {
    ShopCouponDetailResult base = shopCouponCommandService.createShopCoupon(newCouponCommand());
    UUID shopCouponUuid = base.shopCouponUuid();
    Long shopCouponId = shopCouponJpaRepository.findByShopCouponUuid(shopCouponUuid)
        .orElseThrow().getId();
    ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT + 1);
    CountDownLatch start = new CountDownLatch(1);
    List<Future<Boolean>> claims = new ArrayList<>();
    Future<Boolean> update;

    try {
      for (int i = 0; i < REQUEST_COUNT * 2; i++) {
        claims.add(executor.submit(() -> {
          start.await();
          try {
            shopCouponCommandService.increaseIssuedQuantity(shopCouponId);
            return true;
          } catch (BusinessException e) {
            return false;
          }
        }));
      }
      update = executor.submit(() -> {
        start.await();
        try {
          shopCouponCommandService.updateShopCoupon(SHOP_ID, shopCouponUuid,
              new ShopCouponUpdateCommand(null, null, 50, null, null, null, null, false));
          return true;
        } catch (BusinessException e) {
          return false;
        }
      });
      start.countDown();

      long succeededClaims = 0;
      for (Future<Boolean> claim : claims) {
        if (claim.get(30, TimeUnit.SECONDS)) {
          succeededClaims++;
        }
      }
      boolean updated = update.get(30, TimeUnit.SECONDS);

      ShopCouponEntity saved = shopCouponJpaRepository.findById(shopCouponId).orElseThrow();
      assertThat(saved.getIssuedQuantity()).isEqualTo(succeededClaims);
      assertThat(saved.getIssuedQuantity()).isLessThanOrEqualTo(saved.getTotalQuantity());
      if (updated) {
        assertThat(saved.getTotalQuantity()).isEqualTo(50);
      }
    } finally {
      executor.shutdownNow();
    }
  }

  private List<ShopCouponDetailResult> runConcurrently(
      IntFunction<Callable<ShopCouponDetailResult>> task) throws Exception {
    ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT);
    CountDownLatch ready = new CountDownLatch(REQUEST_COUNT);
    CountDownLatch start = new CountDownLatch(1);
    List<Future<ShopCouponDetailResult>> futures = new ArrayList<>();
    List<ShopCouponDetailResult> results = new ArrayList<>();

    try {
      for (int i = 0; i < REQUEST_COUNT; i++) {
        Callable<ShopCouponDetailResult> callable = task.apply(i);
        futures.add(executor.submit(() -> {
          ready.countDown();
          start.await();
          return callable.call();
        }));
      }
      assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
      start.countDown();

      for (Future<ShopCouponDetailResult> future : futures) {
        results.add(future.get(30, TimeUnit.SECONDS));
      }
    } finally {
      executor.shutdownNow();
    }
    return results;
  }

  private ShopCouponCreateCommand newCouponCommand() {
    return new ShopCouponCreateCommand(SHOP_ID, null, "동시 발행 쿠폰", null,
        DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO,
        CouponType.GENERAL, null, 100, 1, START, END);
  }

  private ShopCouponCreateCommand reissueCommand(UUID couponUuid) {
    return new ShopCouponCreateCommand(SHOP_ID, couponUuid, null, null, null, null, null, null,
        null, CouponType.GENERAL, null, 100, 1, START, END);
  }
}
