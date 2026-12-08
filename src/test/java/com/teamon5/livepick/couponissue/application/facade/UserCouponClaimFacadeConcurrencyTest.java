package com.teamon5.livepick.couponissue.application.facade;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.ErrorCode;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
import com.teamon5.livepick.couponissue.application.dto.UserCouponClaimResult;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import com.teamon5.livepick.couponissue.infrastructure.mysql.repository.UserCouponJpaRepository;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository.ShopCouponJpaRepository;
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
class UserCouponClaimFacadeConcurrencyTest {

  private static final int REQUEST_COUNT = 150;
  private static final UUID SHOP_ID = UUID.randomUUID();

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
  private UserCouponClaimFacade userCouponClaimFacade;

  @Autowired
  private CouponRepository couponRepository;

  @Autowired
  private ShopCouponRepository shopCouponRepository;

  @Autowired
  private ShopCouponJpaRepository shopCouponJpaRepository;

  @Autowired
  private UserCouponJpaRepository userCouponJpaRepository;

  @Autowired
  private CouponJpaRepository couponJpaRepository;

  @AfterEach
  void tearDown() {
    userCouponJpaRepository.deleteAllInBatch();
    shopCouponJpaRepository.deleteAllInBatch();
    couponJpaRepository.deleteAllInBatch();
  }

  @Test
  void 받는_사람이_수량보다_많아도_수량만큼만_발급되고_나머지는_수량_소진으로_실패한다() throws Exception {
    UUID shopCouponUuid = createShopCoupon(100, 1);
    List<UUID> userIds = new ArrayList<>();
    for (int i = 0; i < REQUEST_COUNT; i++) {
      userIds.add(UUID.randomUUID());
    }

    List<Outcome> outcomes = runConcurrently(userIds, shopCouponUuid);

    assertThat(outcomes).filteredOn(outcome -> outcome.errorCode() == null).hasSize(100);
    assertThat(outcomes).filteredOn(outcome -> outcome.errorCode() != null)
        .extracting(Outcome::errorCode)
        .allMatch(code -> code == ShopCouponErrorCode.SHOP_COUPON_SOLD_OUT
            || code == CouponIssueErrorCode.CLAIM_LOCK_BUSY);
    assertThat(userCouponJpaRepository.count()).isEqualTo(100);
    assertThat(shopCouponJpaRepository.findByShopCouponUuid(shopCouponUuid).orElseThrow()
        .getIssuedQuantity()).isEqualTo(100);
  }

  @Test
  void 같은_사용자가_동시에_받아도_인당_제한만큼만_발급되고_나머지는_중복_발급으로_실패한다() throws Exception {
    UUID shopCouponUuid = createShopCoupon(null, 2);
    UUID userId = UUID.randomUUID();
    List<UUID> userIds = new ArrayList<>();
    for (int i = 0; i < REQUEST_COUNT; i++) {
      userIds.add(userId);
    }

    List<Outcome> outcomes = runConcurrently(userIds, shopCouponUuid);

    assertThat(outcomes).filteredOn(outcome -> outcome.errorCode() == null).hasSize(2);
    assertThat(outcomes).filteredOn(outcome -> outcome.errorCode() != null)
        .extracting(Outcome::errorCode)
        .allMatch(code -> code == CouponIssueErrorCode.CLAIM_LIMIT_EXCEEDED
            || code == CouponIssueErrorCode.CLAIM_LOCK_BUSY);
    assertThat(userCouponJpaRepository.count()).isEqualTo(2);
    assertThat(shopCouponJpaRepository.findByShopCouponUuid(shopCouponUuid).orElseThrow()
        .getIssuedQuantity()).isEqualTo(2);
  }

  private UUID createShopCoupon(Integer totalQuantity, int perUserLimit) {
    Coupon coupon = couponRepository.save(Coupon.create("동시 발급 쿠폰", null, DiscountType.FIXED,
        new BigDecimal("3000"), null, null, BigDecimal.ZERO));
    LocalDateTime now = LocalDateTime.now();
    ShopCoupon shopCoupon = shopCouponRepository.save(ShopCoupon.create(coupon.getId(), SHOP_ID,
        CouponType.GENERAL, null, totalQuantity, perUserLimit, now.minusHours(1),
        now.plusDays(1)));
    return shopCoupon.getShopCouponUuid();
  }

  private List<Outcome> runConcurrently(List<UUID> userIds, UUID shopCouponUuid)
      throws Exception {
    ExecutorService executor = Executors.newFixedThreadPool(userIds.size());
    CountDownLatch ready = new CountDownLatch(userIds.size());
    CountDownLatch start = new CountDownLatch(1);
    List<Future<UserCouponClaimResult>> futures = new ArrayList<>();

    try {
      for (UUID userId : userIds) {
        futures.add(executor.submit(() -> {
          ready.countDown();
          start.await();
          return userCouponClaimFacade.claimGeneralCoupon(userId, shopCouponUuid);
        }));
      }
      assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
      start.countDown();

      List<Outcome> outcomes = new ArrayList<>();
      for (Future<UserCouponClaimResult> future : futures) {
        outcomes.add(toOutcome(future));
      }
      return outcomes;
    } finally {
      executor.shutdownNow();
    }
  }

  private Outcome toOutcome(Future<UserCouponClaimResult> future) throws Exception {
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
