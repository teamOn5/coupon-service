package com.teamon5.livepick.couponissue.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSearchCondition;
import com.teamon5.livepick.couponissue.application.dto.UserCouponSummaryResult;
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
import org.junit.jupiter.api.Test;

class UserCouponQueryServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final CouponSnapshot SNAPSHOT = new CouponSnapshot("겨울 니트 20% 할인", null,
      DiscountType.PERCENT, null, new BigDecimal("20"), new BigDecimal("5000"),
      new BigDecimal("30000"));

  private final UserCouponRepository userCouponRepository = mock(UserCouponRepository.class);
  private final UserCouponQueryService userCouponQueryService =
      new UserCouponQueryServiceImpl(userCouponRepository);

  @Test
  void 사용자가_받은_발행_ID만_반환한다() {
    UUID userId = UUID.randomUUID();
    given(userCouponRepository.findIssuedShopCouponIds(userId, List.of(1L, 2L, 3L)))
        .willReturn(List.of(1L, 3L));

    assertThat(userCouponQueryService.getClaimedShopCouponIds(userId, List.of(1L, 2L, 3L)))
        .containsExactlyInAnyOrder(1L, 3L);
  }

  @Test
  void 사용자가_없으면_조회하지_않고_빈_값을_반환한다() {
    assertThat(userCouponQueryService.getClaimedShopCouponIds(null, List.of(1L))).isEmpty();

    verifyNoInteractions(userCouponRepository);
  }

  @Test
  void 발행_ID_목록이_비어_있으면_조회하지_않고_빈_값을_반환한다() {
    assertThat(userCouponQueryService.getClaimedShopCouponIds(UUID.randomUUID(), List.of()))
        .isEmpty();

    verifyNoInteractions(userCouponRepository);
  }

  @Test
  void 주문_금액을_주면_사용_가능_여부와_예상_할인액을_계산한다() {
    UserCoupon userCoupon = issuedCoupon(LocalDateTime.now().plusDays(1));
    givenSearchResult(UserCouponStatus.ISSUED, userCoupon);

    PageResult<UserCouponSummaryResult> result = userCouponQueryService.getMyCoupons(
        condition(UserCouponStatus.ISSUED, new BigDecimal("40000")));

    UserCouponSummaryResult summary = result.content().get(0);
    assertThat(summary.userCouponUuid()).isEqualTo(userCoupon.getUserCouponUuid());
    assertThat(summary.status()).isEqualTo(UserCouponStatus.ISSUED);
    assertThat(summary.usable()).isTrue();
    assertThat(summary.expectedDiscountAmount()).isEqualByComparingTo("5000");
    assertThat(result.totalElements()).isEqualTo(1);
  }

  @Test
  void 주문_금액이_없으면_사용_가능_여부와_예상_할인액은_null이다() {
    givenSearchResult(UserCouponStatus.ISSUED, issuedCoupon(LocalDateTime.now().plusDays(1)));

    UserCouponSummaryResult summary = userCouponQueryService.getMyCoupons(
        condition(UserCouponStatus.ISSUED, null)).content().get(0);

    assertThat(summary.usable()).isNull();
    assertThat(summary.expectedDiscountAmount()).isNull();
  }

  @Test
  void 기간이_지난_ISSUED_쿠폰은_EXPIRED로_반환한다() {
    givenSearchResult(UserCouponStatus.EXPIRED, issuedCoupon(LocalDateTime.now().minusSeconds(1)));

    UserCouponSummaryResult summary = userCouponQueryService.getMyCoupons(
        condition(UserCouponStatus.EXPIRED, null)).content().get(0);

    assertThat(summary.status()).isEqualTo(UserCouponStatus.EXPIRED);
  }

  @Test
  void 로그인하지_않으면_401_예외가_발생한다() {
    assertThatThrownBy(() -> userCouponQueryService.getMyCoupons(
        new UserCouponSearchCondition(null, null, UserCouponStatus.ISSUED, null, 0, 20)))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);

    verifyNoInteractions(userCouponRepository);
  }

  private void givenSearchResult(UserCouponStatus status, UserCoupon userCoupon) {
    given(userCouponRepository.searchByUser(eq(USER_ID), eq(SHOP_ID), eq(status),
        any(LocalDateTime.class), eq(0), eq(20)))
        .willReturn(PageResult.of(List.of(userCoupon), 0, 20, 1));
  }

  private UserCouponSearchCondition condition(UserCouponStatus status, BigDecimal orderAmount) {
    return new UserCouponSearchCondition(USER_ID, SHOP_ID, status, orderAmount, 0, 20);
  }

  private UserCoupon issuedCoupon(LocalDateTime expiresAt) {
    return UserCoupon.restore(1L, UUID.randomUUID(), 1L, USER_ID, SHOP_ID, SNAPSHOT,
        UserCouponStatus.ISSUED, IssueSource.CLAIM, null, null, null, expiresAt.minusDays(7),
        expiresAt, null, null, null);
  }
}
