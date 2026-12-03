package com.teamon5.livepick.coupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import com.teamon5.livepick.coupon.infrastructure.mysql.repository.CouponJpaRepository;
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
import org.springframework.transaction.support.TransactionTemplate;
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
  private CouponQueryService couponQueryService;

  @Autowired
  private CouponJpaRepository couponJpaRepository;

  @Autowired
  private TransactionTemplate transactionTemplate;

  @AfterEach
  void tearDown() {
    couponJpaRepository.deleteAllInBatch();
  }

  @Test
  void 같은_내용의_쿠폰을_동시에_생성해도_요청이_누락_없이_모두_저장된다() throws Exception {
    CouponCreateCommand command = new CouponCreateCommand("동시 생성 쿠폰", null,
        DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO);

    List<CouponResult> results = runConcurrently(i -> () ->
        couponCommandService.createCoupon(command));

    List<CouponEntity> saved = couponJpaRepository.findAll();
    assertThat(saved).hasSize(REQUEST_COUNT);
    assertThat(saved).extracting(CouponEntity::getCouponUuid)
        .doesNotHaveDuplicates()
        .containsExactlyInAnyOrderElementsOf(
            results.stream().map(CouponResult::couponUuid).toList());
  }

  @Test
  void 서로_다른_필드를_동시에_수정해도_모든_변경이_반영되고_할인_조합이_깨지지_않는다()
      throws Exception {
    UUID couponUuid = couponCommandService.createCoupon(new CouponCreateCommand("원래 이름",
        "원래 설명", DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO))
        .couponUuid();

    List<CouponResult> results = runConcurrently(i -> () ->
        couponCommandService.updateCoupon(updateCommand(couponUuid, i)));

    CouponResult result = couponQueryService.getCoupon(couponUuid);
    assertThat(results).hasSize(REQUEST_COUNT);
    assertThat(result.name()).startsWith("새 이름 ");
    assertThat(result.description()).startsWith("새 설명 ");
    assertThat(result.minimumOrderAmount()).isGreaterThan(BigDecimal.ZERO);
    if (result.discountType() == DiscountType.FIXED) {
      assertThat(result.discountAmount()).isEqualByComparingTo("5000");
      assertThat(result.discountRate()).isNull();
      assertThat(result.maxDiscountAmount()).isNull();
    } else {
      assertThat(result.discountAmount()).isNull();
      assertThat(result.discountRate()).isEqualByComparingTo("20");
      assertThat(result.maxDiscountAmount()).isEqualByComparingTo("10000");
    }
  }

  @Test
  void 필드마다_같은_값으로_동시에_수정하면_모든_필드가_정확히_그_값으로_바뀐다() throws Exception {
    UUID couponUuid = couponCommandService.createCoupon(new CouponCreateCommand("원래 이름",
        "원래 설명", DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO))
        .couponUuid();

    runConcurrently(i -> () -> couponCommandService.updateCoupon(switch (i % 4) {
      case 0 -> new CouponUpdateCommand(couponUuid, "최종 이름", null, null, null, null, null,
          null);
      case 1 -> new CouponUpdateCommand(couponUuid, null, "최종 설명", null, null, null, null,
          null);
      case 2 -> new CouponUpdateCommand(couponUuid, null, null, DiscountType.PERCENT, null,
          new BigDecimal("20"), new BigDecimal("10000"), null);
      default -> new CouponUpdateCommand(couponUuid, null, null, null, null, null, null,
          new BigDecimal("15000"));
    }));

    CouponResult result = couponQueryService.getCoupon(couponUuid);
    assertThat(result.name()).isEqualTo("최종 이름");
    assertThat(result.description()).isEqualTo("최종 설명");
    assertThat(result.minimumOrderAmount()).isEqualByComparingTo("15000");
    assertThat(result.discountType()).isEqualTo(DiscountType.PERCENT);
    assertThat(result.discountAmount()).isNull();
    assertThat(result.discountRate()).isEqualByComparingTo("20");
    assertThat(result.maxDiscountAmount()).isEqualByComparingTo("10000");
  }

  @Test
  void 먼저_구한_수정_시각으로_늦게_수정해도_수정_시각이_과거로_돌아가지_않는다() {
    UUID couponUuid = couponCommandService.createCoupon(new CouponCreateCommand("원래 이름",
        null, DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO))
        .couponUuid();
    LocalDateTime latest = couponQueryService.getCoupon(couponUuid).updatedAt();
    LocalDateTime earlier = latest.minusMinutes(1);

    transactionTemplate.executeWithoutResult(status -> {
      couponJpaRepository.updateDetails(couponUuid, "새 이름", null, null, earlier);
      couponJpaRepository.updateDiscount(couponUuid, DiscountType.FIXED,
          new BigDecimal("5000"), null, null, earlier);
    });

    CouponResult result = couponQueryService.getCoupon(couponUuid);
    assertThat(result.name()).isEqualTo("새 이름");
    assertThat(result.discountAmount()).isEqualByComparingTo("5000");
    assertThat(result.updatedAt()).isEqualTo(latest);
  }

  private List<CouponResult> runConcurrently(IntFunction<Callable<CouponResult>> task)
      throws Exception {
    ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT);
    CountDownLatch ready = new CountDownLatch(REQUEST_COUNT);
    CountDownLatch start = new CountDownLatch(1);
    List<Future<CouponResult>> futures = new ArrayList<>();
    List<CouponResult> results = new ArrayList<>();

    try {
      for (int i = 0; i < REQUEST_COUNT; i++) {
        Callable<CouponResult> callable = task.apply(i);
        futures.add(executor.submit(() -> {
          ready.countDown();
          start.await();
          return callable.call();
        }));
      }
      assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
      start.countDown();

      for (Future<CouponResult> future : futures) {
        results.add(future.get(30, TimeUnit.SECONDS));
      }
    } finally {
      executor.shutdownNow();
    }
    return results;
  }

  private CouponUpdateCommand updateCommand(UUID couponUuid, int index) {
    return switch (index % 4) {
      case 0 -> new CouponUpdateCommand(couponUuid, "새 이름 " + index, null, null, null, null,
          null, null);
      case 1 -> new CouponUpdateCommand(couponUuid, null, "새 설명 " + index, null, null, null,
          null, null);
      case 2 -> index % 8 == 2
          ? new CouponUpdateCommand(couponUuid, null, null, DiscountType.FIXED,
              new BigDecimal("5000"), null, null, null)
          : new CouponUpdateCommand(couponUuid, null, null, DiscountType.PERCENT, null,
              new BigDecimal("20"), new BigDecimal("10000"), null);
      default -> new CouponUpdateCommand(couponUuid, null, null, null, null, null, null,
          BigDecimal.valueOf(10000L + index));
    };
  }
}
