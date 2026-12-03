package com.teamon5.livepick.couponissue.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import java.math.BigDecimal;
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
@Import(UserCouponRepositoryImpl.class)
class UserCouponRepositoryImplSearchTest {

  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 10, 12, 0);
  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final UUID ORDER_ID = UUID.randomUUID();
  private static final CouponSnapshot SNAPSHOT = new CouponSnapshot("신규 가입 쿠폰", null,
      DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO);

  @Autowired
  private UserCouponRepository userCouponRepository;

  private UserCoupon issued;
  private UserCoupon issuedLater;
  private UserCoupon issuedExpired;
  private UserCoupon reserved;
  private UserCoupon used;
  private UserCoupon expired;
  private UserCoupon otherShop;

  @BeforeEach
  void setUp() {
    issued = save(USER_ID, SHOP_ID, UserCouponStatus.ISSUED, NOW.minusDays(3), NOW.plusDays(1));
    issuedLater = save(USER_ID, SHOP_ID, UserCouponStatus.ISSUED, NOW.minusDays(1),
        NOW.plusDays(1));
    issuedExpired = save(USER_ID, SHOP_ID, UserCouponStatus.ISSUED, NOW.minusDays(5), NOW);
    reserved = save(USER_ID, SHOP_ID, UserCouponStatus.RESERVED, NOW.minusDays(2),
        NOW.plusDays(1));
    used = save(USER_ID, SHOP_ID, UserCouponStatus.USED, NOW.minusDays(2), NOW.plusDays(1));
    expired = save(USER_ID, SHOP_ID, UserCouponStatus.EXPIRED, NOW.minusDays(9),
        NOW.minusDays(1));
    otherShop = save(USER_ID, UUID.randomUUID(), UserCouponStatus.ISSUED, NOW.minusDays(4),
        NOW.plusDays(1));
    save(UUID.randomUUID(), SHOP_ID, UserCouponStatus.ISSUED, NOW.minusDays(1), NOW.plusDays(1));
  }

  @Test
  void ISSUED는_만료_전_쿠폰만_최근_발급순으로_조회하고_RESERVED는_제외한다() {
    PageResult<UserCoupon> result = search(null, UserCouponStatus.ISSUED, 0, 20);

    assertThat(uuidsOf(result)).containsExactly(issuedLater.getUserCouponUuid(),
        issued.getUserCouponUuid(), otherShop.getUserCouponUuid());
  }

  @Test
  void EXPIRED는_저장된_EXPIRED와_기간이_지난_ISSUED를_함께_조회한다() {
    PageResult<UserCoupon> result = search(null, UserCouponStatus.EXPIRED, 0, 20);

    assertThat(uuidsOf(result)).containsExactly(issuedExpired.getUserCouponUuid(),
        expired.getUserCouponUuid());
  }

  @Test
  void USED는_사용한_쿠폰만_조회한다() {
    PageResult<UserCoupon> result = search(null, UserCouponStatus.USED, 0, 20);

    assertThat(uuidsOf(result)).containsExactly(used.getUserCouponUuid());
  }

  @Test
  void 쇼핑몰을_주면_해당_쇼핑몰_쿠폰만_조회한다() {
    PageResult<UserCoupon> result = search(SHOP_ID, UserCouponStatus.ISSUED, 0, 20);

    assertThat(uuidsOf(result)).containsExactly(issuedLater.getUserCouponUuid(),
        issued.getUserCouponUuid());
  }

  @Test
  void 페이지_크기만큼_조회하고_전체_개수를_반환한다() {
    PageResult<UserCoupon> result = search(null, UserCouponStatus.ISSUED, 1, 2);

    assertThat(uuidsOf(result)).containsExactly(otherShop.getUserCouponUuid());
    assertThat(result.totalElements()).isEqualTo(3);
  }

  private PageResult<UserCoupon> search(UUID shopId, UserCouponStatus status, int page,
      int size) {
    return userCouponRepository.searchByUser(USER_ID, shopId, status, NOW, page, size);
  }

  private List<UUID> uuidsOf(PageResult<UserCoupon> result) {
    return result.content().stream().map(UserCoupon::getUserCouponUuid).toList();
  }

  private UserCoupon save(UUID userId, UUID shopId, UserCouponStatus status,
      LocalDateTime issuedAt, LocalDateTime expiresAt) {
    boolean ordered = status == UserCouponStatus.RESERVED || status == UserCouponStatus.USED;
    LocalDateTime orderedAt = ordered ? issuedAt.plusHours(1) : null;
    return userCouponRepository.save(UserCoupon.restore(null, UUID.randomUUID(), 1L, userId,
        shopId, SNAPSHOT, status, IssueSource.CLAIM, null, null, ordered ? ORDER_ID : null,
        issuedAt, expiresAt, orderedAt, status == UserCouponStatus.USED ? orderedAt : null,
        null));
  }
}
