package com.teamon5.livepick.couponissue.infrastructure.mysql.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponissue.infrastructure.mysql.entity.UserCouponEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserCouponEntityMapperTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 9, 0);
  private static final BigDecimal RATE = new BigDecimal("15.00");
  private static final BigDecimal MAX_AMOUNT = new BigDecimal("5000.00");
  private static final BigDecimal MINIMUM = new BigDecimal("20000.00");

  @Test
  void 사용자_쿠폰을_엔티티로_변환하면_스냅샷을_포함한_모든_필드가_옮겨진다() {
    UUID userId = UUID.randomUUID();
    UUID shopId = UUID.randomUUID();
    UUID liveId = UUID.randomUUID();
    UUID issueRequestId = UUID.randomUUID();
    CouponSnapshot snapshot = new CouponSnapshot("라이브 쿠폰", "설명", DiscountType.PERCENT, null,
        RATE, MAX_AMOUNT, MINIMUM);
    UserCoupon userCoupon = UserCoupon.create(3L, userId, shopId, snapshot, IssueSource.LIVE,
        liveId, issueRequestId, NOW, NOW.plusDays(7));

    UserCouponEntity entity = UserCouponEntityMapper.toEntity(userCoupon);

    assertThat(entity.getId()).isNull();
    assertThat(entity.getUserCouponUuid()).isEqualTo(userCoupon.getUserCouponUuid());
    assertThat(entity.getShopCouponId()).isEqualTo(3L);
    assertThat(entity.getUserId()).isEqualTo(userId);
    assertThat(entity.getShopId()).isEqualTo(shopId);
    assertThat(entity.getCouponName()).isEqualTo("라이브 쿠폰");
    assertThat(entity.getCouponDescription()).isEqualTo("설명");
    assertThat(entity.getDiscountType()).isEqualTo(DiscountType.PERCENT);
    assertThat(entity.getDiscountAmount()).isNull();
    assertThat(entity.getDiscountRate()).isEqualByComparingTo(RATE);
    assertThat(entity.getMaxDiscountAmount()).isEqualByComparingTo(MAX_AMOUNT);
    assertThat(entity.getMinimumOrderAmount()).isEqualByComparingTo(MINIMUM);
    assertThat(entity.getStatus()).isEqualTo(UserCouponStatus.ISSUED);
    assertThat(entity.getSource()).isEqualTo(IssueSource.LIVE);
    assertThat(entity.getLiveId()).isEqualTo(liveId);
    assertThat(entity.getIssueRequestId()).isEqualTo(issueRequestId);
    assertThat(entity.getOrderId()).isNull();
    assertThat(entity.getIssuedAt()).isEqualTo(NOW);
    assertThat(entity.getExpiresAt()).isEqualTo(NOW.plusDays(7));
    assertThat(entity.getReservedAt()).isNull();
    assertThat(entity.getUsedAt()).isNull();
    assertThat(entity.getUpdatedAt()).isNull();
  }

  @Test
  void 엔티티를_도메인으로_복원하면_스냅샷과_상태와_일시가_유지된다() {
    UUID orderId = UUID.randomUUID();
    UserCouponEntity entity = new UserCouponEntity(5L, UUID.randomUUID(), 3L, UUID.randomUUID(),
        UUID.randomUUID(), "신규 가입 쿠폰", null, DiscountType.FIXED, new BigDecimal("3000.00"),
        null, null, BigDecimal.ZERO, UserCouponStatus.USED, IssueSource.CLAIM, null, null,
        orderId, NOW, NOW.plusDays(7), NOW.plusHours(1), NOW.plusHours(2), NOW.plusHours(2));

    UserCoupon userCoupon = UserCouponEntityMapper.toDomain(entity);

    assertThat(userCoupon.getId()).isEqualTo(5L);
    assertThat(userCoupon.getUserCouponUuid()).isEqualTo(entity.getUserCouponUuid());
    assertThat(userCoupon.getCouponSnapshot()).isEqualTo(new CouponSnapshot("신규 가입 쿠폰", null,
        DiscountType.FIXED, new BigDecimal("3000.00"), null, null, BigDecimal.ZERO));
    assertThat(userCoupon.getStatus()).isEqualTo(UserCouponStatus.USED);
    assertThat(userCoupon.getOrderId()).isEqualTo(orderId);
    assertThat(userCoupon.getReservedAt()).isEqualTo(NOW.plusHours(1));
    assertThat(userCoupon.getUsedAt()).isEqualTo(NOW.plusHours(2));
    assertThat(userCoupon.getUpdatedAt()).isEqualTo(NOW.plusHours(2));
  }
}
