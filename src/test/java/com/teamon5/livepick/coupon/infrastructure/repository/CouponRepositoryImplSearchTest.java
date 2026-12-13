package com.teamon5.livepick.coupon.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import java.math.BigDecimal;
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
@Import(CouponRepositoryImpl.class)
class CouponRepositoryImplSearchTest {

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

  @Autowired
  private CouponRepository couponRepository;

  private Coupon percentWithSign;
  private Coupon fixedWithUnderscore;
  private Coupon fixedWinter;
  private Coupon percentSpring;

  @BeforeEach
  void setUp() {
    percentWithSign = save(percentCoupon("가을 10% 할인"));
    fixedWithUnderscore = save(fixedCoupon("겨울_특가"));
    fixedWinter = save(fixedCoupon("겨울 니트"));
    percentSpring = save(percentCoupon("봄 세일"));
  }

  @Test
  void 키워드의_퍼센트는_문자_그대로_검색한다() {
    PageResult<Coupon> result = couponRepository.search(null, null, "%", 0, 20);

    assertThat(uuidsOf(result)).containsExactly(percentWithSign.getCouponUuid());
  }

  @Test
  void 키워드의_언더스코어는_문자_그대로_검색한다() {
    PageResult<Coupon> result = couponRepository.search(null, null, "_", 0, 20);

    assertThat(uuidsOf(result)).containsExactly(fixedWithUnderscore.getCouponUuid());
  }

  @Test
  void 키워드가_쿠폰명에_포함된_쿠폰을_검색한다() {
    PageResult<Coupon> result = couponRepository.search(null, null, " 겨울 ", 0, 20);

    assertThat(uuidsOf(result)).containsExactlyInAnyOrder(
        fixedWithUnderscore.getCouponUuid(), fixedWinter.getCouponUuid());
  }

  @Test
  void 쿠폰_ID_목록과_할인_방식과_키워드를_모두_만족하는_쿠폰만_검색한다() {
    PageResult<Coupon> result = couponRepository.search(
        List.of(fixedWinter.getCouponUuid(), percentSpring.getCouponUuid(),
            fixedWithUnderscore.getCouponUuid()),
        DiscountType.FIXED, "니트", 0, 20);

    assertThat(uuidsOf(result)).containsExactly(fixedWinter.getCouponUuid());
  }

  @Test
  void 조건이_없으면_전체를_페이지_크기만큼_조회한다() {
    PageResult<Coupon> result = couponRepository.search(null, null, null, 1, 3);

    assertThat(result.content()).hasSize(1);
    assertThat(result.totalElements()).isEqualTo(4);
    assertThat(result.totalPages()).isEqualTo(2);
    assertThat(result.hasNext()).isFalse();
  }

  @Test
  void 쿠폰명_키워드로_쿠폰_목록을_검색하고_결과가_없으면_빈_목록을_반환한다() {
    List<Coupon> matched = couponRepository.findAllByNameKeyword("겨울");

    assertThat(matched).extracting(Coupon::getCouponUuid)
        .containsExactlyInAnyOrder(fixedWithUnderscore.getCouponUuid(),
            fixedWinter.getCouponUuid());
    assertThat(couponRepository.findAllByNameKeyword("없는 쿠폰")).isEmpty();
  }

  private Coupon save(Coupon coupon) {
    couponRepository.save(coupon);
    return coupon;
  }

  private List<UUID> uuidsOf(PageResult<Coupon> result) {
    return result.content().stream().map(Coupon::getCouponUuid).toList();
  }

  private static Coupon percentCoupon(String name) {
    return Coupon.create(name, null, DiscountType.PERCENT, null, new BigDecimal("10"), null,
        BigDecimal.ZERO);
  }

  private static Coupon fixedCoupon(String name) {
    return Coupon.create(name, null, DiscountType.FIXED, new BigDecimal("1000"), null, null,
        BigDecimal.ZERO);
  }
}
