package com.teamon5.livepick.shopcoupon.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Testcontainers
@Import(ShopCouponRepositoryImpl.class)
class ShopCouponRepositoryImplSearchAllTest {

  private static final LocalDateTime NOW = LocalDateTime.now();
  private static final UUID SHOP_A = UUID.randomUUID();
  private static final UUID SHOP_B = UUID.randomUUID();

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

  @Autowired
  private ShopCouponRepository shopCouponRepository;

  private ShopCoupon issuingA;
  private ShopCoupon scheduledA;
  private ShopCoupon issuingB;
  private ShopCoupon deletedA;

  @BeforeEach
  void setUp() {
    issuingA = save(SHOP_A, 1L, CouponType.GENERAL, NOW.minusHours(1));
    scheduledA = save(SHOP_A, 2L, CouponType.LIVE, NOW.plusDays(1));
    issuingB = save(SHOP_B, 3L, CouponType.GENERAL, NOW.minusHours(1));
    deletedA = save(SHOP_A, 4L, CouponType.GENERAL, NOW.minusHours(1));
    shopCouponRepository.softDelete(deletedA.getId(), NOW);
  }

  @Test
  void 삭제된_발행은_삭제_포함_옵션이_꺼져_있으면_제외한다() {
    PageResult<ShopCoupon> result = shopCouponRepository.searchAll(null, null, null, null,
        false, 0, 20);

    assertThat(ids(result)).containsExactlyInAnyOrder(issuingA.getId(), scheduledA.getId(),
        issuingB.getId());
  }

  @Test
  void 삭제_포함_옵션이_켜져_있으면_삭제된_발행도_포함한다() {
    PageResult<ShopCoupon> result = shopCouponRepository.searchAll(null, null, null, null,
        true, 0, 20);

    assertThat(ids(result)).containsExactlyInAnyOrder(issuingA.getId(), scheduledA.getId(),
        issuingB.getId(), deletedA.getId());
  }

  @Test
  void 쇼핑몰_타입_상태와_쿠폰_ID_목록으로_거르고_쇼핑몰을_지정하지_않으면_전체에서_찾는다() {
    assertThat(ids(shopCouponRepository.searchAll(SHOP_A, CouponType.GENERAL,
        ShopCouponStatus.ISSUING, null, false, 0, 20)))
        .containsExactly(issuingA.getId());
    assertThat(ids(shopCouponRepository.searchAll(null, null, null,
        List.of(2L, 3L), false, 0, 20)))
        .containsExactlyInAnyOrder(scheduledA.getId(), issuingB.getId());
  }

  private ShopCoupon save(UUID shopId, Long couponId, CouponType couponType,
      LocalDateTime startAt) {
    return shopCouponRepository.save(ShopCoupon.create(couponId, shopId, couponType,
        couponType == CouponType.LIVE ? 0 : null, 100, 1, startAt, startAt.plusDays(2)));
  }

  private List<Long> ids(PageResult<ShopCoupon> result) {
    return result.content().stream().map(ShopCoupon::getId).toList();
  }
}
