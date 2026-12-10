package com.teamon5.livepick.couponusage.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.ErrorCode;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import com.teamon5.livepick.couponissue.infrastructure.mysql.repository.UserCouponJpaRepository;
import com.teamon5.livepick.couponusage.domain.exception.CouponUsageErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@ActiveProfiles("test")
@Testcontainers
class UserCouponReservationConcurrencyTest {

  private static final int REQUEST_COUNT = 150;
  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final BigDecimal ORDER_AMOUNT = new BigDecimal("49900");
  private static final CouponSnapshot SNAPSHOT = new CouponSnapshot("3,000원 할인", null,
      DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO);

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.0");

  @Container
  static GenericContainer<?> redis = new GenericContainer<>("redis:7")
      .withExposedPorts(6379);

  @DynamicPropertySource
  static void redisProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.redis.host", redis::getHost);
    registry.add("spring.data.redis.port", redis::getFirstMappedPort);
  }

  @Autowired
  private UserCouponUsageService userCouponUsageService;

  @Autowired
  private UserCouponRepository userCouponRepository;

  @Autowired
  private UserCouponJpaRepository userCouponJpaRepository;

  @AfterEach
  void tearDown() {
    userCouponJpaRepository.deleteAllInBatch();
  }

  @Test
  void 다른_주문이_동시에_예약해도_한_주문만_예약되고_나머지는_예약_중_충돌로_실패한다() throws Exception {
    UUID userCouponUuid = issuedCoupon();
    List<UUID> orderIds = new ArrayList<>();
    for (int i = 0; i < REQUEST_COUNT; i++) {
      orderIds.add(UUID.randomUUID());
    }

    List<Outcome> outcomes = reserveConcurrently(userCouponUuid, orderIds);

    assertThat(outcomes).filteredOn(outcome -> outcome.errorCode() == null).hasSize(1);
    assertThat(outcomes).filteredOn(outcome -> outcome.errorCode() != null)
        .extracting(Outcome::errorCode)
        .allMatch(code -> code == CouponUsageErrorCode.USER_COUPON_RESERVED_BY_OTHER_ORDER);
    UserCoupon stored = userCouponRepository.findByUserCouponUuid(userCouponUuid).orElseThrow();
    assertThat(stored.getStatus()).isEqualTo(UserCouponStatus.RESERVED);
    assertThat(stored.getOrderId()).isNotNull();
  }

  @Test
  void 같은_주문이_동시에_여러_번_와도_예약은_한_번만_되고_모두_같은_결과를_받는다() throws Exception {
    UUID userCouponUuid = issuedCoupon();
    UUID orderId = UUID.randomUUID();
    List<UUID> orderIds = new ArrayList<>();
    for (int i = 0; i < REQUEST_COUNT; i++) {
      orderIds.add(orderId);
    }

    List<Outcome> outcomes = reserveConcurrently(userCouponUuid, orderIds);

    assertThat(outcomes).filteredOn(outcome -> outcome.errorCode() == null).hasSize(REQUEST_COUNT);
    UserCoupon stored = userCouponRepository.findByUserCouponUuid(userCouponUuid).orElseThrow();
    assertThat(stored.getStatus()).isEqualTo(UserCouponStatus.RESERVED);
    assertThat(stored.getOrderId()).isEqualTo(orderId);
  }

  private UUID issuedCoupon() {
    LocalDateTime now = LocalDateTime.now();
    return userCouponRepository.save(UserCoupon.create(1L, USER_ID, SHOP_ID, SNAPSHOT,
        IssueSource.CLAIM, null, null, now.minusHours(1), now.plusDays(7))).getUserCouponUuid();
  }

  private List<Outcome> reserveConcurrently(UUID userCouponUuid, List<UUID> orderIds)
      throws Exception {
    ExecutorService executor = Executors.newFixedThreadPool(orderIds.size());
    CountDownLatch ready = new CountDownLatch(orderIds.size());
    CountDownLatch start = new CountDownLatch(1);
    List<Future<?>> futures = new ArrayList<>();

    try {
      for (UUID orderId : orderIds) {
        futures.add(executor.submit(() -> {
          ready.countDown();
          start.await();
          return userCouponUsageService.reserve(userCouponUuid, USER_ID, SHOP_ID, orderId,
              ORDER_AMOUNT, LocalDateTime.now());
        }));
      }
      assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
      start.countDown();

      List<Outcome> outcomes = new ArrayList<>();
      for (Future<?> future : futures) {
        outcomes.add(toOutcome(future));
      }
      return outcomes;
    } finally {
      executor.shutdownNow();
    }
  }

  private Outcome toOutcome(Future<?> future) throws Exception {
    try {
      future.get(30, TimeUnit.SECONDS);
      return new Outcome(null);
    } catch (ExecutionException e) {
      if (e.getCause() instanceof BusinessException businessException) {
        return new Outcome(businessException.getErrorCode());
      }
      throw e;
    }
  }

  private record Outcome(ErrorCode errorCode) {
  }
}
