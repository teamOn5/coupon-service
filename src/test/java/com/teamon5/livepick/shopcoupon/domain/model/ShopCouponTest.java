package com.teamon5.livepick.shopcoupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ShopCouponTest {

  private static final Long COUPON_ID = 1L;
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 1, 9, 0);
  private static final LocalDateTime END = START.plusDays(7);

  @Test
  void 일반_쿠폰을_생성하면_발급_수량_0_활성_상태로_외부_식별자가_발급된다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 100,
        2, START, END);

    assertThat(shopCoupon.getId()).isNull();
    assertThat(shopCoupon.getShopCouponUuid()).isNotNull();
    assertThat(shopCoupon.getCouponId()).isEqualTo(COUPON_ID);
    assertThat(shopCoupon.getShopId()).isEqualTo(SHOP_ID);
    assertThat(shopCoupon.getCouponType()).isEqualTo(CouponType.GENERAL);
    assertThat(shopCoupon.getUnlockViewerCount()).isNull();
    assertThat(shopCoupon.getTotalQuantity()).isEqualTo(100);
    assertThat(shopCoupon.getIssuedQuantity()).isZero();
    assertThat(shopCoupon.getPerUserLimit()).isEqualTo(2);
    assertThat(shopCoupon.getStartAt()).isEqualTo(START);
    assertThat(shopCoupon.getEndAt()).isEqualTo(END);
    assertThat(shopCoupon.isActive()).isTrue();
    assertThat(shopCoupon.getDeletedAt()).isNull();
  }

  @ParameterizedTest
  @MethodSource("statusesByPeriod")
  void 생성하면_현재_시각과_발급_기간으로_상태가_정해진다(LocalDateTime startAt,
      LocalDateTime endAt, ShopCouponStatus expected) {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, null,
        null, startAt, endAt);

    assertThat(shopCoupon.getStatus()).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("soldOutCases")
  void 발급_수량이_총_발급_수량에_닿으면_소진이다(Integer totalQuantity, int issuedQuantity,
      boolean expected) {
    assertThat(restore(totalQuantity, issuedQuantity, null).isSoldOut()).isEqualTo(expected);
  }

  @Test
  void 삭제_일시가_있으면_삭제된_발행이다() {
    assertThat(restore(10, 0, null).isDeleted()).isFalse();
    assertThat(restore(10, 0, END).isDeleted()).isTrue();
  }

  @Test
  void 발행한_쇼핑몰인지_확인한다() {
    ShopCoupon shopCoupon = restore(10, 0, null);

    assertThat(shopCoupon.belongsTo(SHOP_ID)).isTrue();
    assertThat(shopCoupon.belongsTo(UUID.randomUUID())).isFalse();
  }

  @Test
  void 라이브_쿠폰은_공개_조건_0으로_즉시_공개하도록_생성할_수_있다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.LIVE, 0, null, null,
        START, END);

    assertThat(shopCoupon.getUnlockViewerCount()).isZero();
    assertThat(shopCoupon.getTotalQuantity()).isNull();
  }

  @Test
  void 인당_발급_제한_없이_생성하면_1로_설정된다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, null,
        null, START, END);

    assertThat(shopCoupon.getPerUserLimit()).isEqualTo(1);
  }

  @ParameterizedTest
  @MethodSource("invalidCouponTypes")
  void 쿠폰_타입과_공개_조건이_맞지_않으면_예외가_발생한다(CouponType couponType,
      Integer unlockViewerCount) {
    assertErrorCode(() -> ShopCoupon.create(COUPON_ID, SHOP_ID, couponType, unlockViewerCount,
        null, null, START, END), ShopCouponErrorCode.INVALID_COUPON_TYPE);
  }

  @ParameterizedTest
  @MethodSource("invalidPeriods")
  void 발급_시작이_종료보다_앞서지_않으면_예외가_발생한다(LocalDateTime startAt,
      LocalDateTime endAt) {
    assertErrorCode(() -> ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, null,
        null, startAt, endAt), ShopCouponErrorCode.INVALID_ISSUE_PERIOD);
  }

  @Test
  void 총_발급_수량이_1_미만이면_예외가_발생한다() {
    assertErrorCode(() -> ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 0, null,
        START, END), ShopCouponErrorCode.INVALID_ISSUE_QUANTITY);
  }

  @Test
  void 인당_발급_제한이_1_미만이면_예외가_발생한다() {
    assertErrorCode(() -> ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, null, 0,
        START, END), ShopCouponErrorCode.INVALID_PER_USER_LIMIT);
  }

  @ParameterizedTest
  @MethodSource("invalidIssuedQuantities")
  void 복원할_발급_수량이_0_미만이거나_총_발급_수량을_넘으면_예외가_발생한다(Integer totalQuantity,
      int issuedQuantity) {
    assertErrorCode(() -> restore(totalQuantity, issuedQuantity, null),
        ShopCouponErrorCode.INVALID_ISSUE_QUANTITY);
  }

  @Test
  void 복원하면_id와_발급_수량과_일시가_유지된다() {
    LocalDateTime deletedAt = END.plusDays(1);

    ShopCoupon shopCoupon = restore(10, 10, deletedAt);

    assertThat(shopCoupon.getId()).isEqualTo(3L);
    assertThat(shopCoupon.getIssuedQuantity()).isEqualTo(10);
    assertThat(shopCoupon.isActive()).isFalse();
    assertThat(shopCoupon.getStatus()).isEqualTo(ShopCouponStatus.INACTIVE);
    assertThat(shopCoupon.getCreatedAt()).isEqualTo(START);
    assertThat(shopCoupon.getUpdatedAt()).isEqualTo(START.plusHours(1));
    assertThat(shopCoupon.getDeletedAt()).isEqualTo(deletedAt);
  }

  @Test
  void 발급_기간_안의_일반_쿠폰은_받을_수_있다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 10,
        1, START, END);

    shopCoupon.validateClaimableAt(START.plusDays(1));
  }

  @Test
  void 라이브_쿠폰은_받을_수_없다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.LIVE, 0, null, null,
        START, END);

    assertThatThrownBy(() -> shopCoupon.validateClaimableAt(START.plusDays(1)))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(ShopCouponErrorCode.LIVE_COUPON_NOT_CLAIMABLE);
  }

  @ParameterizedTest
  @MethodSource("notClaimablePeriods")
  void 발급_기간_밖이면_받을_수_없다(LocalDateTime now) {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 10,
        1, START, END);

    assertErrorCode(() -> shopCoupon.validateClaimableAt(now),
        ShopCouponErrorCode.SHOP_COUPON_NOT_CLAIMABLE);
  }

  @Test
  void 비활성이거나_삭제된_쿠폰은_받을_수_없다() {
    assertErrorCode(() -> restore(10, 0, null).validateClaimableAt(START.plusDays(1)),
        ShopCouponErrorCode.SHOP_COUPON_NOT_CLAIMABLE);
    assertErrorCode(() -> restore(10, 0, END.plusDays(1)).validateClaimableAt(START.plusDays(1)),
        ShopCouponErrorCode.SHOP_COUPON_NOT_CLAIMABLE);
  }

  @Test
  void 내부_발급은_라이브_쿠폰도_발급_기간_안이면_통과한다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.LIVE, 0, null, null,
        START, END);

    shopCoupon.validateIssuableAt(START.plusDays(1));
  }

  @Test
  void 내부_발급은_발급_수량이_소진되면_예외가_발생한다() {
    ShopCoupon shopCoupon = ShopCoupon.restore(3L, UUID.randomUUID(), COUPON_ID, SHOP_ID,
        CouponType.GENERAL, null, 10, 10, 1, START, END, true, ShopCouponStatus.ISSUING, START,
        START.plusHours(1), null);

    assertErrorCode(() -> shopCoupon.validateIssuableAt(START.plusDays(1)),
        ShopCouponErrorCode.SHOP_COUPON_SOLD_OUT);
  }

  @Test
  void 내부_발급은_삭제된_쿠폰이면_예외가_발생한다() {
    assertErrorCode(() -> restore(10, 0, START).validateIssuableAt(START.plusDays(1)),
        ShopCouponErrorCode.SHOP_COUPON_NOT_CLAIMABLE);
  }

  @Test
  void 발급_전에는_시작_시각과_인당_제한을_바꿀_수_있다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 10,
        1, START, END);
    LocalDateTime now = START.minusDays(1);

    ShopCoupon updated = shopCoupon.update(null, 3, START.plusHours(2), null, null, now);

    assertThat(updated.getPerUserLimit()).isEqualTo(3);
    assertThat(updated.getStartAt()).isEqualTo(START.plusHours(2));
    assertThat(updated.getStatus()).isEqualTo(ShopCouponStatus.SCHEDULED);
    assertThat(updated.getShopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
  }

  @Test
  void 발급_전에는_인당_제한을_낮출_수_없다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 10,
        3, START, END);

    assertErrorCode(() -> shopCoupon.update(null, 2, null, null, null, START.minusDays(1)),
        ShopCouponErrorCode.SHOP_COUPON_UPDATE_NOT_ALLOWED);
  }

  @Test
  void 발급_중에는_시작_시각을_바꿀_수_없다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 10,
        1, START, END);

    assertErrorCode(() -> shopCoupon.update(null, null, START.minusHours(1), null, null,
        START.plusDays(1)), ShopCouponErrorCode.SHOP_COUPON_UPDATE_NOT_ALLOWED);
  }

  @Test
  void 발급_중에는_종료_시각을_연장만_할_수_있다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 10,
        1, START, END);
    LocalDateTime now = START.plusDays(1);

    assertThat(shopCoupon.update(null, null, null, END.plusDays(3), null, now).getEndAt())
        .isEqualTo(END.plusDays(3));
    assertErrorCode(() -> shopCoupon.update(null, null, null, END.minusDays(1), null, now),
        ShopCouponErrorCode.SHOP_COUPON_UPDATE_NOT_ALLOWED);
  }

  @Test
  void 종료된_쿠폰은_종료_시각을_바꿀_수_없지만_비활성화는_할_수_있다() {
    ShopCoupon shopCoupon = ShopCoupon.create(COUPON_ID, SHOP_ID, CouponType.GENERAL, null, 10,
        1, START, END);
    LocalDateTime now = END.plusDays(1);

    assertErrorCode(() -> shopCoupon.update(null, null, null, END.plusDays(3), null, now),
        ShopCouponErrorCode.SHOP_COUPON_UPDATE_NOT_ALLOWED);
    ShopCoupon inactive = shopCoupon.update(null, null, null, null, false, now);
    assertThat(inactive.isActive()).isFalse();
    assertThat(inactive.getStatus()).isEqualTo(ShopCouponStatus.INACTIVE);
  }

  @Test
  void 발급_수량은_이미_발급된_수량보다_작게_바꿀_수_없다() {
    ShopCoupon shopCoupon = restore(10, 4, null);
    LocalDateTime now = START.plusDays(1);

    assertThat(shopCoupon.update(4, null, null, null, null, now).getTotalQuantity()).isEqualTo(4);
    assertErrorCode(() -> shopCoupon.update(3, null, null, null, null, now),
        ShopCouponErrorCode.SHOP_COUPON_UPDATE_NOT_ALLOWED);
  }

  private static ShopCoupon restore(Integer totalQuantity, int issuedQuantity,
      LocalDateTime deletedAt) {
    return ShopCoupon.restore(3L, UUID.randomUUID(), COUPON_ID, SHOP_ID, CouponType.GENERAL, null,
        totalQuantity, issuedQuantity, 1, START, END, false, ShopCouponStatus.INACTIVE, START,
        START.plusHours(1), deletedAt);
  }

  private static Stream<Arguments> soldOutCases() {
    return Stream.of(
        Arguments.of(10, 9, false),
        Arguments.of(10, 10, true),
        Arguments.of(null, 1000, false));
  }

  private static Stream<Arguments> statusesByPeriod() {
    LocalDateTime now = LocalDateTime.now();
    return Stream.of(
        Arguments.of(now.plusDays(1), now.plusDays(2), ShopCouponStatus.SCHEDULED),
        Arguments.of(now.minusDays(1), now.plusDays(1), ShopCouponStatus.ISSUING),
        Arguments.of(now.minusDays(2), now.minusDays(1), ShopCouponStatus.ENDED));
  }

  private static Stream<LocalDateTime> notClaimablePeriods() {
    return Stream.of(START.minusMinutes(1), END, END.plusDays(1));
  }

  private static Stream<Arguments> invalidCouponTypes() {
    return Stream.of(
        Arguments.of(null, null),
        Arguments.of(CouponType.LIVE, null),
        Arguments.of(CouponType.LIVE, -1),
        Arguments.of(CouponType.GENERAL, 0));
  }

  private static Stream<Arguments> invalidPeriods() {
    return Stream.of(
        Arguments.of(null, END),
        Arguments.of(START, null),
        Arguments.of(START, START),
        Arguments.of(END, START));
  }

  private static Stream<Arguments> invalidIssuedQuantities() {
    return Stream.of(
        Arguments.of(null, -1),
        Arguments.of(10, 11));
  }

  private void assertErrorCode(Runnable action, ShopCouponErrorCode errorCode) {
    assertThatThrownBy(action::run)
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(errorCode);
  }
}
