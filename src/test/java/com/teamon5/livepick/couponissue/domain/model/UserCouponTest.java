package com.teamon5.livepick.couponissue.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class UserCouponTest {

  private static final Long SHOP_COUPON_ID = 1L;
  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final UUID LIVE_ID = UUID.randomUUID();
  private static final UUID ORDER_ID = UUID.randomUUID();
  private static final LocalDateTime ISSUED_AT = LocalDateTime.of(2026, 12, 1, 9, 0);
  private static final LocalDateTime EXPIRES_AT = ISSUED_AT.plusDays(30);
  private static final CouponSnapshot SNAPSHOT = new CouponSnapshot("신규 가입 쿠폰", null,
      DiscountType.FIXED, new BigDecimal("3000"), null, null, BigDecimal.ZERO);

  @Test
  void 발급하면_ISSUED_상태로_외부_식별자가_생기고_주문_정보는_비어_있다() {
    UUID issueRequestId = UUID.randomUUID();

    UserCoupon userCoupon = UserCoupon.create(SHOP_COUPON_ID, USER_ID, SHOP_ID, SNAPSHOT,
        IssueSource.LIVE, LIVE_ID, issueRequestId, ISSUED_AT, EXPIRES_AT);

    assertThat(userCoupon.getId()).isNull();
    assertThat(userCoupon.getUserCouponUuid()).isNotNull();
    assertThat(userCoupon.getShopCouponId()).isEqualTo(SHOP_COUPON_ID);
    assertThat(userCoupon.getUserId()).isEqualTo(USER_ID);
    assertThat(userCoupon.getShopId()).isEqualTo(SHOP_ID);
    assertThat(userCoupon.getCouponSnapshot()).isEqualTo(SNAPSHOT);
    assertThat(userCoupon.getStatus()).isEqualTo(UserCouponStatus.ISSUED);
    assertThat(userCoupon.getSource()).isEqualTo(IssueSource.LIVE);
    assertThat(userCoupon.getLiveId()).isEqualTo(LIVE_ID);
    assertThat(userCoupon.getIssueRequestId()).isEqualTo(issueRequestId);
    assertThat(userCoupon.getOrderId()).isNull();
    assertThat(userCoupon.getIssuedAt()).isEqualTo(ISSUED_AT);
    assertThat(userCoupon.getExpiresAt()).isEqualTo(EXPIRES_AT);
    assertThat(userCoupon.getReservedAt()).isNull();
    assertThat(userCoupon.getUsedAt()).isNull();
  }

  @ParameterizedTest
  @MethodSource("invalidSources")
  void 발급_경로와_라이브_ID가_맞지_않으면_예외가_발생한다(IssueSource source, UUID liveId) {
    assertErrorCode(() -> UserCoupon.create(SHOP_COUPON_ID, USER_ID, SHOP_ID, SNAPSHOT, source,
        liveId, null, ISSUED_AT, EXPIRES_AT), CouponIssueErrorCode.INVALID_ISSUE_SOURCE);
  }

  @Test
  void 시스템_발급은_라이브_ID_없이_발급되고_라이브_ID가_있으면_예외가_발생한다() {
    UserCoupon userCoupon = UserCoupon.create(SHOP_COUPON_ID, USER_ID, SHOP_ID, SNAPSHOT,
        IssueSource.SYSTEM, null, null, ISSUED_AT, EXPIRES_AT);

    assertThat(userCoupon.getSource()).isEqualTo(IssueSource.SYSTEM);
    assertErrorCode(() -> UserCoupon.create(SHOP_COUPON_ID, USER_ID, SHOP_ID, SNAPSHOT,
        IssueSource.SYSTEM, UUID.randomUUID(), null, ISSUED_AT, EXPIRES_AT),
        CouponIssueErrorCode.INVALID_ISSUE_SOURCE);
  }

  @ParameterizedTest
  @MethodSource("invalidExpiries")
  void 만료_시각이_발급_시각보다_뒤가_아니면_예외가_발생한다(LocalDateTime issuedAt,
      LocalDateTime expiresAt) {
    assertErrorCode(() -> UserCoupon.create(SHOP_COUPON_ID, USER_ID, SHOP_ID, SNAPSHOT,
        IssueSource.CLAIM, null, null, issuedAt, expiresAt),
        CouponIssueErrorCode.INVALID_EXPIRES_AT);
  }

  @ParameterizedTest
  @MethodSource("validStates")
  void 상태와_주문_정보가_맞으면_복원된다(UserCouponStatus status, UUID orderId,
      LocalDateTime reservedAt, LocalDateTime usedAt) {
    LocalDateTime updatedAt = ISSUED_AT.plusHours(2);

    UserCoupon userCoupon = restore(status, orderId, reservedAt, usedAt, updatedAt);

    assertThat(userCoupon.getId()).isEqualTo(7L);
    assertThat(userCoupon.getStatus()).isEqualTo(status);
    assertThat(userCoupon.getOrderId()).isEqualTo(orderId);
    assertThat(userCoupon.getReservedAt()).isEqualTo(reservedAt);
    assertThat(userCoupon.getUsedAt()).isEqualTo(usedAt);
    assertThat(userCoupon.getUpdatedAt()).isEqualTo(updatedAt);
  }

  @ParameterizedTest
  @MethodSource("invalidStates")
  void 상태와_주문_정보가_맞지_않으면_복원할_때_예외가_발생한다(UserCouponStatus status,
      UUID orderId, LocalDateTime reservedAt, LocalDateTime usedAt) {
    assertErrorCode(() -> restore(status, orderId, reservedAt, usedAt, ISSUED_AT),
        CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
  }

  @Test
  void 만료_시각이_지난_ISSUED_쿠폰은_EXPIRED로_판단한다() {
    UserCoupon userCoupon = restore(UserCouponStatus.ISSUED, null, null, null, ISSUED_AT);

    assertThat(userCoupon.statusAt(EXPIRES_AT.minusSeconds(1)))
        .isEqualTo(UserCouponStatus.ISSUED);
    assertThat(userCoupon.statusAt(EXPIRES_AT)).isEqualTo(UserCouponStatus.EXPIRED);
  }

  @Test
  void ISSUED가_아닌_쿠폰은_만료_시각이_지나도_저장된_상태를_유지한다() {
    LocalDateTime usedAt = ISSUED_AT.plusHours(1);
    UserCoupon userCoupon = restore(UserCouponStatus.USED, ORDER_ID, usedAt, usedAt, usedAt);

    assertThat(userCoupon.statusAt(EXPIRES_AT.plusDays(1))).isEqualTo(UserCouponStatus.USED);
  }

  @Test
  void 발급된_쿠폰을_예약하면_RESERVED가_되고_주문과_예약_시각이_기록된다() {
    LocalDateTime now = ISSUED_AT.plusHours(1);
    UserCoupon issued = restore(UserCouponStatus.ISSUED, null, null, null, ISSUED_AT);

    UserCoupon reserved = issued.reserve(ORDER_ID, now);

    assertThat(reserved.getStatus()).isEqualTo(UserCouponStatus.RESERVED);
    assertThat(reserved.getOrderId()).isEqualTo(ORDER_ID);
    assertThat(reserved.getReservedAt()).isEqualTo(now);
    assertThat(reserved.getUsedAt()).isNull();
  }

  @Test
  void 예약된_쿠폰을_사용하면_USED가_되고_예약_정보는_유지된다() {
    LocalDateTime reservedAt = ISSUED_AT.plusHours(1);
    LocalDateTime usedAt = reservedAt.plusMinutes(5);
    UserCoupon reserved =
        restore(UserCouponStatus.RESERVED, ORDER_ID, reservedAt, null, reservedAt);

    UserCoupon used = reserved.markUsed(usedAt);

    assertThat(used.getStatus()).isEqualTo(UserCouponStatus.USED);
    assertThat(used.getOrderId()).isEqualTo(ORDER_ID);
    assertThat(used.getReservedAt()).isEqualTo(reservedAt);
    assertThat(used.getUsedAt()).isEqualTo(usedAt);
  }

  @Test
  void 예약을_풀면_만료_전에는_ISSUED가_되고_마지막_주문_ID는_남는다() {
    LocalDateTime reservedAt = ISSUED_AT.plusHours(1);
    UserCoupon reserved =
        restore(UserCouponStatus.RESERVED, ORDER_ID, reservedAt, null, reservedAt);

    UserCoupon released = reserved.release(reservedAt.plusMinutes(30));

    assertThat(released.getStatus()).isEqualTo(UserCouponStatus.ISSUED);
    assertThat(released.getOrderId()).isEqualTo(ORDER_ID);
    assertThat(released.getReservedAt()).isNull();
  }

  @Test
  void 사용을_취소할_때_기간이_지났으면_EXPIRED가_된다() {
    LocalDateTime usedAt = EXPIRES_AT.minusDays(1);
    UserCoupon used = restore(UserCouponStatus.USED, ORDER_ID, usedAt, usedAt, usedAt);

    UserCoupon released = used.release(EXPIRES_AT.plusMinutes(1));

    assertThat(released.getStatus()).isEqualTo(UserCouponStatus.EXPIRED);
    assertThat(released.getOrderId()).isEqualTo(ORDER_ID);
    assertThat(released.getUsedAt()).isNull();
  }

  @Test
  void 예약되지_않은_쿠폰은_사용하거나_풀_수_없다() {
    UserCoupon issued = restore(UserCouponStatus.ISSUED, null, null, null, ISSUED_AT);

    assertErrorCode(() -> issued.markUsed(ISSUED_AT.plusHours(1)),
        CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
    assertErrorCode(() -> issued.release(ISSUED_AT.plusHours(1)),
        CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
  }

  @Test
  void 이미_예약된_쿠폰은_다시_예약할_수_없다() {
    LocalDateTime reservedAt = ISSUED_AT.plusHours(1);
    UserCoupon reserved =
        restore(UserCouponStatus.RESERVED, ORDER_ID, reservedAt, null, reservedAt);

    assertErrorCode(() -> reserved.reserve(UUID.randomUUID(), reservedAt.plusMinutes(1)),
        CouponIssueErrorCode.INVALID_USER_COUPON_STATUS);
  }

  private static UserCoupon restore(UserCouponStatus status, UUID orderId,
      LocalDateTime reservedAt, LocalDateTime usedAt, LocalDateTime updatedAt) {
    return UserCoupon.restore(7L, UUID.randomUUID(), SHOP_COUPON_ID, USER_ID, SHOP_ID, SNAPSHOT,
        status, IssueSource.CLAIM, null, null, orderId, ISSUED_AT, EXPIRES_AT, reservedAt, usedAt,
        updatedAt);
  }

  private static Stream<Arguments> invalidSources() {
    return Stream.of(
        Arguments.of(null, null),
        Arguments.of(IssueSource.LIVE, null),
        Arguments.of(IssueSource.CLAIM, LIVE_ID));
  }

  private static Stream<Arguments> invalidExpiries() {
    return Stream.of(
        Arguments.of(null, EXPIRES_AT),
        Arguments.of(ISSUED_AT, null),
        Arguments.of(ISSUED_AT, ISSUED_AT),
        Arguments.of(EXPIRES_AT, ISSUED_AT));
  }

  private static Stream<Arguments> validStates() {
    LocalDateTime reservedAt = ISSUED_AT.plusHours(1);
    LocalDateTime usedAt = reservedAt.plusMinutes(5);
    return Stream.of(
        Arguments.of(UserCouponStatus.ISSUED, null, null, null),
        Arguments.of(UserCouponStatus.ISSUED, ORDER_ID, null, null),
        Arguments.of(UserCouponStatus.RESERVED, ORDER_ID, reservedAt, null),
        Arguments.of(UserCouponStatus.USED, ORDER_ID, reservedAt, usedAt),
        Arguments.of(UserCouponStatus.EXPIRED, null, null, null));
  }

  private static Stream<Arguments> invalidStates() {
    LocalDateTime reservedAt = ISSUED_AT.plusHours(1);
    LocalDateTime usedAt = reservedAt.plusMinutes(5);
    return Stream.of(
        Arguments.of(null, null, null, null),
        Arguments.of(UserCouponStatus.ISSUED, null, null, usedAt),
        Arguments.of(UserCouponStatus.RESERVED, null, reservedAt, null),
        Arguments.of(UserCouponStatus.RESERVED, ORDER_ID, null, null),
        Arguments.of(UserCouponStatus.RESERVED, ORDER_ID, reservedAt, usedAt),
        Arguments.of(UserCouponStatus.USED, null, reservedAt, usedAt),
        Arguments.of(UserCouponStatus.USED, ORDER_ID, reservedAt, null),
        Arguments.of(UserCouponStatus.EXPIRED, null, null, usedAt));
  }

  private void assertErrorCode(Runnable action, CouponIssueErrorCode errorCode) {
    assertThatThrownBy(action::run)
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(errorCode);
  }
}
