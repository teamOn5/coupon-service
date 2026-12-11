package com.teamon5.livepick.couponusage.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.ErrorCode;
import com.teamon5.livepick.couponissue.application.service.UserCouponCommandService;
import com.teamon5.livepick.couponissue.application.service.UserCouponQueryService;
import com.teamon5.livepick.couponissue.domain.enums.DiscountType;
import com.teamon5.livepick.couponissue.domain.enums.IssueSource;
import com.teamon5.livepick.couponissue.domain.enums.UserCouponStatus;
import com.teamon5.livepick.couponissue.domain.model.CouponSnapshot;
import com.teamon5.livepick.couponissue.domain.model.UserCoupon;
import com.teamon5.livepick.couponusage.application.dto.UserCouponReservationResult;
import com.teamon5.livepick.couponusage.domain.exception.CouponUsageErrorCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserCouponUsageServiceImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 20, 12, 0);
  private static final LocalDateTime ISSUED_AT = NOW.minusDays(1);
  private static final LocalDateTime EXPIRES_AT = NOW.plusDays(7);
  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final UUID ORDER_ID = UUID.randomUUID();
  private static final CouponSnapshot SNAPSHOT = new CouponSnapshot("3,000원 할인", null,
      DiscountType.FIXED, new BigDecimal("3000"), null, null, new BigDecimal("30000"));

  private final UserCouponCommandService userCouponCommandService =
      mock(UserCouponCommandService.class);
  private final UserCouponQueryService userCouponQueryService = mock(UserCouponQueryService.class);
  private final UserCouponUsageService service =
      new UserCouponUsageServiceImpl(userCouponCommandService, userCouponQueryService);

  @Test
  void 발급된_쿠폰을_예약하면_할인액과_RESERVED_상태를_반환하고_저장한다() {
    UserCoupon issued = issued();
    stubLocked(issued);
    stubSave();

    UserCouponReservationResult result = service.reserve(issued.getUserCouponUuid(), USER_ID,
        SHOP_ID, ORDER_ID, new BigDecimal("49900"), NOW);

    assertThat(result.status()).isEqualTo(UserCouponStatus.RESERVED);
    assertThat(result.discountAmount()).isEqualByComparingTo("3000");
    assertThat(result.reservedAt()).isEqualTo(NOW);
    verify(userCouponCommandService).save(any(UserCoupon.class));
  }

  @Test
  void 같은_주문으로_다시_예약하면_처음_결과를_반환하고_저장하지_않는다() {
    UserCoupon reserved = reservedBy(ORDER_ID, NOW.minusMinutes(5));
    stubLocked(reserved);

    UserCouponReservationResult result = service.reserve(reserved.getUserCouponUuid(), USER_ID,
        SHOP_ID, ORDER_ID, new BigDecimal("49900"), NOW);

    assertThat(result.status()).isEqualTo(UserCouponStatus.RESERVED);
    assertThat(result.reservedAt()).isEqualTo(NOW.minusMinutes(5));
    verify(userCouponCommandService, never()).save(any());
  }

  @Test
  void 다른_주문이_예약_중이면_409를_던진다() {
    UserCoupon reserved = reservedBy(UUID.randomUUID(), NOW.minusMinutes(5));
    stubLocked(reserved);

    assertErrorCode(() -> service.reserve(reserved.getUserCouponUuid(), USER_ID, SHOP_ID,
            ORDER_ID, new BigDecimal("49900"), NOW),
        CouponUsageErrorCode.USER_COUPON_RESERVED_BY_OTHER_ORDER);
  }

  @Test
  void 이미_사용된_쿠폰이면_409를_던진다() {
    UserCoupon used = usedBy(UUID.randomUUID());
    stubLocked(used);

    assertErrorCode(() -> service.reserve(used.getUserCouponUuid(), USER_ID, SHOP_ID, ORDER_ID,
        new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_ALREADY_USED);
  }

  @Test
  void 기간이_지난_쿠폰이면_400을_던진다() {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), USER_ID, SHOP_ID, ORDER_ID,
            new BigDecimal("49900"), EXPIRES_AT.plusSeconds(1)),
        CouponUsageErrorCode.USER_COUPON_EXPIRED);
  }

  @Test
  void 최소_주문_금액에_못_미치면_400을_던진다() {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), USER_ID, SHOP_ID, ORDER_ID,
        new BigDecimal("29999"), NOW), CouponUsageErrorCode.MIN_ORDER_AMOUNT_NOT_MET);
  }

  @Test
  void 쿠폰_주인이_아니면_403을_던진다() {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), UUID.randomUUID(), SHOP_ID,
        ORDER_ID, new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_FORBIDDEN);
  }

  @Test
  void 주문_쇼핑몰이_쿠폰_쇼핑몰과_다르면_400을_던진다() {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), USER_ID, UUID.randomUUID(),
        ORDER_ID, new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_SHOP_MISMATCH);
  }

  @Test
  void 없는_쿠폰이면_404를_던진다() {
    UUID userCouponUuid = UUID.randomUUID();
    given(userCouponCommandService.getForUpdate(userCouponUuid)).willReturn(Optional.empty());

    assertErrorCode(() -> service.reserve(userCouponUuid, USER_ID, SHOP_ID, ORDER_ID,
        new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_NOT_FOUND);
  }

  @Test
  void 예약_해제_시각이_지난_예약만_풀어_ISSUED로_되돌린다() {
    UserCoupon stale = reservedBy(ORDER_ID, NOW.minusMinutes(31));
    UserCoupon fresh = reservedBy(UUID.randomUUID(), NOW.minusMinutes(10));
    given(userCouponQueryService.getReservedBefore(NOW.minusMinutes(30)))
        .willReturn(List.of(stale, fresh));
    given(userCouponCommandService.getForUpdate(stale.getUserCouponUuid()))
        .willReturn(Optional.of(stale));
    given(userCouponCommandService.getForUpdate(fresh.getUserCouponUuid()))
        .willReturn(Optional.of(fresh));
    stubSave();

    int released = service.releaseStaleReservations(NOW);

    assertThat(released).isEqualTo(1);
    verify(userCouponCommandService).save(any(UserCoupon.class));
  }

  @Test
  void 사용_완료_처리는_예약한_주문과_같을_때만_USED로_바꾼다() {
    UserCoupon reserved = reservedBy(ORDER_ID, NOW.minusMinutes(5));
    stubLocked(reserved);
    stubSave();

    service.markUsed(reserved.getUserCouponUuid(), ORDER_ID, NOW);

    verify(userCouponCommandService).save(any(UserCoupon.class));
  }

  @Test
  void 다른_주문의_사용_처리는_409를_던진다() {
    UserCoupon reserved = reservedBy(ORDER_ID, NOW.minusMinutes(5));
    stubLocked(reserved);

    assertErrorCode(
        () -> service.markUsed(reserved.getUserCouponUuid(), UUID.randomUUID(), NOW),
        CouponUsageErrorCode.USER_COUPON_NOT_RESERVED);
  }

  private void stubLocked(UserCoupon userCoupon) {
    given(userCouponCommandService.getForUpdate(userCoupon.getUserCouponUuid()))
        .willReturn(Optional.of(userCoupon));
  }

  private void stubSave() {
    willAnswer(invocation -> invocation.getArgument(0)).given(userCouponCommandService)
        .save(any(UserCoupon.class));
  }

  private static UserCoupon issued() {
    return UserCoupon.restore(1L, UUID.randomUUID(), 1L, USER_ID, SHOP_ID, SNAPSHOT,
        UserCouponStatus.ISSUED, IssueSource.CLAIM, null, null, null, ISSUED_AT, EXPIRES_AT, null,
        null, ISSUED_AT);
  }

  private static UserCoupon reservedBy(UUID orderId, LocalDateTime reservedAt) {
    return UserCoupon.restore(2L, UUID.randomUUID(), 1L, USER_ID, SHOP_ID, SNAPSHOT,
        UserCouponStatus.RESERVED, IssueSource.CLAIM, null, null, orderId, ISSUED_AT, EXPIRES_AT,
        reservedAt, null, reservedAt);
  }

  private static UserCoupon usedBy(UUID orderId) {
    LocalDateTime usedAt = NOW.minusMinutes(1);
    return UserCoupon.restore(3L, UUID.randomUUID(), 1L, USER_ID, SHOP_ID, SNAPSHOT,
        UserCouponStatus.USED, IssueSource.CLAIM, null, null, orderId, ISSUED_AT, EXPIRES_AT,
        usedAt.minusMinutes(5), usedAt, usedAt);
  }

  private static void assertErrorCode(Runnable action, ErrorCode errorCode) {
    assertThatThrownBy(action::run)
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(errorCode);
  }
}
