package com.teamon5.livepick.shopcoupon.infrastructure.mysql.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@ActiveProfiles("test")
@Testcontainers
@Transactional
class ShopCouponJpaRepositoryIncreaseTest {

  private static final LocalDateTime NOW = LocalDateTime.now();

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.0");

  @Autowired
  private ShopCouponRepository shopCouponRepository;

  @Autowired
  private ShopCouponJpaRepository shopCouponJpaRepository;

  @AfterEach
  void tearDown() {
    shopCouponJpaRepository.deleteAllInBatch();
  }

  @Test
  void 활성_쿠폰은_수량이_남아_있으면_발급_수량이_증가한다() {
    ShopCoupon shopCoupon = shopCouponRepository.save(ShopCoupon.create(1L, UUID.randomUUID(),
        CouponType.GENERAL, null, 10, 1, NOW.minusHours(1), NOW.plusDays(1)));

    assertThat(shopCouponJpaRepository.increaseIssuedQuantity(shopCoupon.getId())).isEqualTo(1);
    assertThat(shopCouponJpaRepository.findById(shopCoupon.getId()).orElseThrow()
        .getIssuedQuantity()).isEqualTo(1);
  }

  @Test
  void 비활성화된_쿠폰은_수량이_남아_있어도_발급_수량이_증가하지_않는다() {
    ShopCoupon shopCoupon = shopCouponRepository.save(restoreInactive(null));

    assertThat(shopCouponJpaRepository.increaseIssuedQuantity(shopCoupon.getId())).isZero();
    assertThat(shopCouponJpaRepository.findById(shopCoupon.getId()).orElseThrow()
        .getIssuedQuantity()).isZero();
  }

  @Test
  void 삭제된_쿠폰은_수량이_남아_있어도_발급_수량이_증가하지_않는다() {
    ShopCoupon shopCoupon = shopCouponRepository.save(restoreInactive(NOW));

    assertThat(shopCouponJpaRepository.increaseIssuedQuantity(shopCoupon.getId())).isZero();
  }

  @Test
  void 활성_쿠폰을_삭제하면_deletedAt이_채워지고_두_번째_삭제는_실패한다() {
    ShopCoupon shopCoupon = shopCouponRepository.save(ShopCoupon.create(1L, UUID.randomUUID(),
        CouponType.GENERAL, null, 10, 1, NOW.minusHours(1), NOW.plusDays(1)));

    LocalDateTime deletedAt = LocalDateTime.of(2026, 12, 8, 10, 0);

    assertThat(shopCouponRepository.softDelete(shopCoupon.getId(), deletedAt)).isTrue();
    assertThat(shopCouponRepository.softDelete(shopCoupon.getId(), deletedAt)).isFalse();
    assertThat(shopCouponJpaRepository.findById(shopCoupon.getId()).orElseThrow()
        .getDeletedAt()).isEqualTo(deletedAt);
  }

  private static ShopCoupon restoreInactive(LocalDateTime deletedAt) {
    return ShopCoupon.restore(null, UUID.randomUUID(), 1L, UUID.randomUUID(),
        CouponType.GENERAL, null, 10, 0, 1, NOW.minusHours(1), NOW.plusDays(1), false,
        ShopCouponStatus.INACTIVE, NOW, NOW, deletedAt);
  }
}
