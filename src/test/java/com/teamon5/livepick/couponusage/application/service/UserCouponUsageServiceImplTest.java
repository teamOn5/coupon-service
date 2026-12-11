package com.teamon5.livepick.couponusage.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.ErrorCode;
import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventTopics;
import com.msa.common.event.coupon.CouponReservationCanceledEvent;
import com.teamon5.livepick.couponusage.domain.repository.CouponUsageOutboxRepository;
import org.mockito.ArgumentCaptor;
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
  private static final CouponSnapshot SNAPSHOT = new CouponSnapshot("3,000???좎씤", null,
      DiscountType.FIXED, new BigDecimal("3000"), null, null, new BigDecimal("30000"));

  private final UserCouponCommandService userCouponCommandService =
      mock(UserCouponCommandService.class);
  private final UserCouponQueryService userCouponQueryService = mock(UserCouponQueryService.class);
  private final CouponUsageOutboxRepository couponUsageOutboxRepository =
      mock(CouponUsageOutboxRepository.class);
  private final UserCouponUsageService service =
      new UserCouponUsageServiceImpl(userCouponCommandService, userCouponQueryService,
          couponUsageOutboxRepository);

  @Test
  void ?ъ슜_痍⑥냼_湲곕줉?_二쇰Ц_ID瑜??댁?_?대깽?몃?_荑좏룿_?좏뵿_outbox????ν븳??) {
    UUID userCouponUuid = UUID.randomUUID();
    UUID shopId = UUID.randomUUID();

    service.recordUsageCanceled(userCouponUuid, ORDER_ID, shopId, NOW);

    ArgumentCaptor<EventEnvelope<?>> captor = ArgumentCaptor.forClass(EventEnvelope.class);
    verify(couponUsageOutboxRepository).save(eq(EventTopics.COUPON_EVENTS), captor.capture());
    CouponReservationCanceledEvent payload = (CouponReservationCanceledEvent) captor.getValue().payload();
    assertThat(payload.orderUuid()).isEqualTo(ORDER_ID);
    assertThat(payload.userCouponUuid()).isEqualTo(userCouponUuid);
    assertThat(payload.shopUuid()).isEqualTo(shopId);
  }

  @Test
  void 諛쒓툒??荑좏룿???덉빟?섎㈃_?좎씤?↔낵_RESERVED_?곹깭瑜?諛섑솚?섍퀬_??ν븳??) {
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
  void 媛숈?_二쇰Ц?쇰줈_?ㅼ떆_?덉빟?섎㈃_泥섏쓬_寃곌낵瑜?諛섑솚?섍퀬_??ν븯吏_?딅뒗??) {
    UserCoupon reserved = reservedBy(ORDER_ID, NOW.minusMinutes(5));
    stubLocked(reserved);

    UserCouponReservationResult result = service.reserve(reserved.getUserCouponUuid(), USER_ID,
        SHOP_ID, ORDER_ID, new BigDecimal("49900"), NOW);

    assertThat(result.status()).isEqualTo(UserCouponStatus.RESERVED);
    assertThat(result.reservedAt()).isEqualTo(NOW.minusMinutes(5));
    verify(userCouponCommandService, never()).save(any());
  }

  @Test
  void ?ㅻⅨ_二쇰Ц???덉빟_以묒씠硫?409瑜??섏쭊??) {
    UserCoupon reserved = reservedBy(UUID.randomUUID(), NOW.minusMinutes(5));
    stubLocked(reserved);

    assertErrorCode(() -> service.reserve(reserved.getUserCouponUuid(), USER_ID, SHOP_ID,
            ORDER_ID, new BigDecimal("49900"), NOW),
        CouponUsageErrorCode.USER_COUPON_RESERVED_BY_OTHER_ORDER);
  }

  @Test
  void ?대?_?ъ슜??荑좏룿?대㈃_409瑜??섏쭊??) {
    UserCoupon used = usedBy(UUID.randomUUID());
    stubLocked(used);

    assertErrorCode(() -> service.reserve(used.getUserCouponUuid(), USER_ID, SHOP_ID, ORDER_ID,
        new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_ALREADY_USED);
  }

  @Test
  void 湲곌컙??吏??荑좏룿?대㈃_400???섏쭊??) {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), USER_ID, SHOP_ID, ORDER_ID,
            new BigDecimal("49900"), EXPIRES_AT.plusSeconds(1)),
        CouponUsageErrorCode.USER_COUPON_EXPIRED);
  }

  @Test
  void 理쒖냼_二쇰Ц_湲덉븸??紐?誘몄튂硫?400???섏쭊??) {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), USER_ID, SHOP_ID, ORDER_ID,
        new BigDecimal("29999"), NOW), CouponUsageErrorCode.MIN_ORDER_AMOUNT_NOT_MET);
  }

  @Test
  void 荑좏룿_二쇱씤???꾨땲硫?403???섏쭊??) {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), UUID.randomUUID(), SHOP_ID,
        ORDER_ID, new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_FORBIDDEN);
  }

  @Test
  void 二쇰Ц_?쇳븨紐곗씠_荑좏룿_?쇳븨紐곌낵_?ㅻⅤ硫?400???섏쭊??) {
    UserCoupon issued = issued();
    stubLocked(issued);

    assertErrorCode(() -> service.reserve(issued.getUserCouponUuid(), USER_ID, UUID.randomUUID(),
        ORDER_ID, new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_SHOP_MISMATCH);
  }

  @Test
  void ?녿뒗_荑좏룿?대㈃_404瑜??섏쭊??) {
    UUID userCouponUuid = UUID.randomUUID();
    given(userCouponCommandService.getForUpdate(userCouponUuid)).willReturn(Optional.empty());

    assertErrorCode(() -> service.reserve(userCouponUuid, USER_ID, SHOP_ID, ORDER_ID,
        new BigDecimal("49900"), NOW), CouponUsageErrorCode.USER_COUPON_NOT_FOUND);
  }

  @Test
  void ?댁젣_?쒓컖??吏??二쇰Ц?_媛숈?_二쇰Ц???덉빟_荑좏룿??紐⑤몢_???ISSUED濡??섎룎由곕떎() {
    UserCoupon stale = reservedBy(ORDER_ID, NOW.minusMinutes(61));
    UserCoupon sibling = reservedBy(ORDER_ID, NOW.minusMinutes(10));
    given(userCouponQueryService.getReservedBefore(NOW.minusHours(1)))
        .willReturn(List.of(stale));
    given(userCouponCommandService.getForUpdateByOrderId(ORDER_ID))
        .willReturn(List.of(stale, sibling));
    stubSave();

    int released = service.releaseStaleReservations(NOW);

    assertThat(released).isEqualTo(2);
    verify(userCouponCommandService, times(2)).save(any(UserCoupon.class));
  }

  @Test
  void 寃곗젣_?꾨즺??二쇰Ц???덉빟_荑좏룿??紐⑤몢_?ъ슜_?꾨즺濡?諛붽씔??) {
    UserCoupon first = reservedBy(ORDER_ID, NOW.minusMinutes(5));
    UserCoupon second = reservedBy(ORDER_ID, NOW.minusMinutes(5));
    given(userCouponCommandService.getForUpdateByOrderId(ORDER_ID))
        .willReturn(List.of(first, second));
    stubSave();

    service.markUsedByOrder(ORDER_ID, NOW);

    verify(userCouponCommandService, times(2)).save(any(UserCoupon.class));
  }

  @Test
  void 寃곗젣_?꾨즺媛_?붿쓣_???대?_?由?荑좏룿?_?ъ슜_痍⑥냼_湲곕줉???④릿??) {
    UserCoupon released = releasedBy(ORDER_ID);
    given(userCouponCommandService.getForUpdateByOrderId(ORDER_ID))
        .willReturn(List.of(released));

    service.markUsedByOrder(ORDER_ID, NOW);

    verify(userCouponCommandService, never()).save(any());
    verify(couponUsageOutboxRepository).save(eq(EventTopics.COUPON_EVENTS), any());
  }

  @Test
  void 二쇰Ц_痍⑥냼???ъ슜_?꾨즺_荑좏룿??蹂듦뎄?섍퀬_?대?_?由?荑좏룿?_嫄대뱶由ъ?_?딅뒗??) {
    UserCoupon used = usedBy(ORDER_ID);
    UserCoupon released = releasedBy(ORDER_ID);
    given(userCouponCommandService.getForUpdateByOrderId(ORDER_ID))
        .willReturn(List.of(used, released));
    stubSave();

    service.releaseByOrder(ORDER_ID, NOW);

    verify(userCouponCommandService, times(1)).save(any(UserCoupon.class));
  }

  private static UserCoupon releasedBy(UUID orderId) {
    return UserCoupon.restore(4L, UUID.randomUUID(), 1L, USER_ID, SHOP_ID, SNAPSHOT,
        UserCouponStatus.ISSUED, IssueSource.CLAIM, null, null, orderId, ISSUED_AT, EXPIRES_AT,
        null, null, NOW.minusMinutes(1));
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

