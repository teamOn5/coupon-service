package com.teamon5.livepick.shopcoupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventTopics;
import com.msa.common.event.coupon.CouponDeactivateReason;
import com.msa.common.event.coupon.CouponDeactivatedEvent;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponUpdateCommand;
import com.teamon5.livepick.coupon.application.service.CouponCommandService;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponUpdateCommand;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponOutboxRepository;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ShopCouponCommandServiceImplTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 2, 10, 0);
  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 0, 0);
  private static final LocalDateTime END = LocalDateTime.of(2026, 12, 31, 14, 59);
  private static final UUID SHOP_ID = UUID.randomUUID();
  private static final UUID COUPON_UUID = UUID.randomUUID();
  private static final Long COUPON_ID = 7L;

  private final ShopCouponRepository shopCouponRepository = mock(ShopCouponRepository.class);
  private final ShopCouponOutboxRepository shopCouponOutboxRepository =
      mock(ShopCouponOutboxRepository.class);
  private final CouponCommandService couponCommandService = mock(CouponCommandService.class);
  private final CouponQueryService couponQueryService = mock(CouponQueryService.class);
  private final ShopCouponCommandService shopCouponCommandService =
      new ShopCouponCommandServiceImpl(shopCouponRepository, shopCouponOutboxRepository,
          couponCommandService, couponQueryService);

  @Test
  void 발행을_삭제하면_soft_delete하고_취소_이벤트를_outbox에_남긴다() {
    ShopCoupon shopCoupon = activeShopCoupon(SHOP_ID);
    given(shopCouponRepository.findByShopCouponUuid(shopCoupon.getShopCouponUuid()))
        .willReturn(Optional.of(shopCoupon));
    given(shopCouponRepository.softDelete(eq(shopCoupon.getId()), any())).willReturn(true);
    given(couponQueryService.getCouponsByIds(List.of(COUPON_ID)))
        .willReturn(Map.of(COUPON_ID, coupon(COUPON_UUID)));

    shopCouponCommandService.deleteShopCoupon(SHOP_ID, shopCoupon.getShopCouponUuid());

    ArgumentCaptor<EventEnvelope<?>> envelope = ArgumentCaptor.forClass(EventEnvelope.class);
    verify(shopCouponOutboxRepository).save(eq(EventTopics.COUPON_EVENTS), envelope.capture());
    CouponDeactivatedEvent event = (CouponDeactivatedEvent) envelope.getValue().payload();
    assertThat(event.shopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
    assertThat(event.couponUuid()).isEqualTo(COUPON_UUID);
    assertThat(event.reason()).isEqualTo(CouponDeactivateReason.SELLER_DELETED);
  }

  @Test
  void 다른_쇼핑몰의_발행을_삭제하면_403을_반환하고_아무것도_바꾸지_않는다() {
    ShopCoupon shopCoupon = activeShopCoupon(UUID.randomUUID());
    given(shopCouponRepository.findByShopCouponUuid(shopCoupon.getShopCouponUuid()))
        .willReturn(Optional.of(shopCoupon));

    assertThatThrownBy(() -> shopCouponCommandService.deleteShopCoupon(SHOP_ID,
        shopCoupon.getShopCouponUuid()))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN));
    verify(shopCouponRepository, never()).softDelete(any(), any());
    verify(shopCouponOutboxRepository, never()).save(any(), any());
  }

  @Test
  void 이미_삭제된_발행을_삭제하면_404를_반환한다() {
    ShopCoupon deleted = ShopCoupon.restore(1L, UUID.randomUUID(), COUPON_ID, SHOP_ID,
        CouponType.GENERAL, null, 500, 0, 1, START, END, true, ShopCouponStatus.ISSUING, NOW,
        NOW, NOW);
    given(shopCouponRepository.findByShopCouponUuid(deleted.getShopCouponUuid()))
        .willReturn(Optional.of(deleted));

    assertThatThrownBy(() -> shopCouponCommandService.deleteShopCoupon(SHOP_ID,
        deleted.getShopCouponUuid()))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND));
    verify(shopCouponRepository, never()).softDelete(any(), any());
  }

  @Test
  void 발행_이름을_수정하면_쿠폰_정책의_이름을_바꾼다() {
    ShopCoupon shopCoupon = activeShopCoupon(SHOP_ID);
    stubLockedShopCoupon(shopCoupon);
    given(couponQueryService.getCouponsByIds(List.of(COUPON_ID)))
        .willReturn(Map.of(COUPON_ID, coupon(COUPON_UUID)));
    given(couponCommandService.updateCoupon(any(CouponUpdateCommand.class)))
        .willReturn(coupon(COUPON_UUID));
    given(shopCouponRepository.save(any(ShopCoupon.class))).willAnswer(i -> i.getArgument(0));

    ShopCouponDetailResult result = shopCouponCommandService.updateShopCoupon(SHOP_ID,
        shopCoupon.getShopCouponUuid(), updateCommand("겨울 니트 30% 할인", null, null, null,
            null, null, false));

    ArgumentCaptor<CouponUpdateCommand> captor =
        ArgumentCaptor.forClass(CouponUpdateCommand.class);
    verify(couponCommandService).updateCoupon(captor.capture());
    assertThat(captor.getValue().couponUuid()).isEqualTo(COUPON_UUID);
    assertThat(captor.getValue().name()).isEqualTo("겨울 니트 30% 할인");
    assertThat(captor.getValue().hasDiscountChange()).isFalse();
    assertThat(result.shopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
  }

  @Test
  void 발행_수량을_수정하면_잠근_행을_갱신하고_쿠폰_정책은_건드리지_않는다() {
    ShopCoupon shopCoupon = activeShopCoupon(SHOP_ID);
    stubLockedShopCoupon(shopCoupon);
    given(couponQueryService.getCouponsByIds(List.of(COUPON_ID)))
        .willReturn(Map.of(COUPON_ID, coupon(COUPON_UUID)));
    given(shopCouponRepository.save(any(ShopCoupon.class))).willAnswer(i -> i.getArgument(0));

    shopCouponCommandService.updateShopCoupon(SHOP_ID, shopCoupon.getShopCouponUuid(),
        updateCommand(null, null, 300, null, null, null, false));

    ArgumentCaptor<ShopCoupon> captor = ArgumentCaptor.forClass(ShopCoupon.class);
    verify(shopCouponRepository).save(captor.capture());
    assertThat(captor.getValue().getTotalQuantity()).isEqualTo(300);
    verify(couponCommandService, never()).updateCoupon(any());
  }

  @Test
  void 할인_조건이나_쿠폰_타입을_보내면_400을_반환하고_아무것도_바꾸지_않는다() {
    ShopCouponUpdateCommand command = updateCommand("새 이름", null, null, null, null, null, true);

    assertThatThrownBy(() -> shopCouponCommandService.updateShopCoupon(SHOP_ID, UUID.randomUUID(),
        command))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(ShopCouponErrorCode.IMMUTABLE_FIELD_UPDATE));
    verify(shopCouponRepository, never()).findByShopCouponUuidForUpdate(any());
    verify(shopCouponRepository, never()).save(any());
  }

  @Test
  void 다른_쇼핑몰의_발행을_수정하면_403을_반환하고_저장하지_않는다() {
    ShopCoupon shopCoupon = activeShopCoupon(UUID.randomUUID());
    stubLockedShopCoupon(shopCoupon);

    assertThatThrownBy(() -> shopCouponCommandService.updateShopCoupon(SHOP_ID,
        shopCoupon.getShopCouponUuid(), updateCommand(null, null, 300, null, null, null, false)))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN));
    verify(shopCouponRepository, never()).save(any());
  }

  private void stubLockedShopCoupon(ShopCoupon shopCoupon) {
    given(shopCouponRepository.findByShopCouponUuidForUpdate(shopCoupon.getShopCouponUuid()))
        .willReturn(Optional.of(shopCoupon));
  }

  private ShopCouponUpdateCommand updateCommand(String couponName, String couponDescription,
      Integer totalQuantity, Integer perUserLimit, LocalDateTime startAt, LocalDateTime endAt,
      boolean hasImmutableFields) {
    return new ShopCouponUpdateCommand(couponName, couponDescription, totalQuantity,
        perUserLimit, startAt, endAt, null, hasImmutableFields);
  }

  private ShopCoupon activeShopCoupon(UUID shopId) {
    return ShopCoupon.restore(1L, UUID.randomUUID(), COUPON_ID, shopId, CouponType.GENERAL,
        null, 500, 0, 1, START, END, true, ShopCouponStatus.SCHEDULED, NOW, NOW, null);
  }

  @Test
  void 새_쿠폰을_발행하면_쿠폰과_발행을_함께_저장하고_발행_정보를_반환한다() {
    CouponResult coupon = coupon(COUPON_UUID);
    given(couponCommandService.createCoupon(any(CouponCreateCommand.class))).willReturn(coupon);
    given(couponQueryService.getCouponId(COUPON_UUID)).willReturn(COUPON_ID);
    given(couponQueryService.getCouponsByIds(List.of(COUPON_ID)))
        .willReturn(Map.of(COUPON_ID, coupon));
    given(shopCouponRepository.save(any(ShopCoupon.class))).willAnswer(i -> i.getArgument(0));

    ShopCouponDetailResult result = shopCouponCommandService.createShopCoupon(newCouponCommand());

    ArgumentCaptor<CouponCreateCommand> couponCaptor =
        ArgumentCaptor.forClass(CouponCreateCommand.class);
    verify(couponCommandService).createCoupon(couponCaptor.capture());
    assertThat(couponCaptor.getValue().name()).isEqualTo("겨울 니트 20% 할인");
    assertThat(couponCaptor.getValue().discountType()).isEqualTo(DiscountType.PERCENT);

    ArgumentCaptor<ShopCoupon> shopCouponCaptor = ArgumentCaptor.forClass(ShopCoupon.class);
    verify(shopCouponRepository).save(shopCouponCaptor.capture());
    ShopCoupon saved = shopCouponCaptor.getValue();
    assertThat(saved.getCouponId()).isEqualTo(COUPON_ID);
    assertThat(saved.getShopId()).isEqualTo(SHOP_ID);
    assertThat(saved.getCouponType()).isEqualTo(CouponType.GENERAL);
    assertThat(saved.getPerUserLimit()).isEqualTo(1);
    assertThat(result.shopCouponUuid()).isEqualTo(saved.getShopCouponUuid());
    assertThat(result.coupon()).isEqualTo(coupon);
  }

  @Test
  void 기존_쿠폰을_같은_쇼핑몰에_다시_발행하면_발행만_추가하고_쿠폰은_새로_만들지_않는다() {
    CouponResult coupon = coupon(COUPON_UUID);
    given(couponQueryService.getCouponId(COUPON_UUID)).willReturn(COUPON_ID);
    given(shopCouponRepository.existsByShopIdAndCouponId(SHOP_ID, COUPON_ID)).willReturn(true);
    given(couponQueryService.getCouponsByIds(List.of(COUPON_ID)))
        .willReturn(Map.of(COUPON_ID, coupon));
    given(shopCouponRepository.save(any(ShopCoupon.class))).willAnswer(i -> i.getArgument(0));

    ShopCouponDetailResult result =
        shopCouponCommandService.createShopCoupon(reissueCommand(COUPON_UUID));

    verify(couponCommandService, never()).createCoupon(any());
    verify(shopCouponRepository).save(any(ShopCoupon.class));
    assertThat(result.coupon()).isEqualTo(coupon);
  }

  @Test
  void 다른_쇼핑몰의_쿠폰을_다시_발행하면_403을_반환하고_저장하지_않는다() {
    given(couponQueryService.getCouponId(COUPON_UUID)).willReturn(COUPON_ID);
    given(shopCouponRepository.existsByShopIdAndCouponId(SHOP_ID, COUPON_ID)).willReturn(false);

    assertThatThrownBy(() -> shopCouponCommandService.createShopCoupon(
        reissueCommand(COUPON_UUID)))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN));
    verify(shopCouponRepository, never()).save(any());
  }

  @Test
  void 없는_쿠폰을_다시_발행하면_404를_반환한다() {
    given(couponQueryService.getCouponId(COUPON_UUID))
        .willThrow(new BusinessException(CouponErrorCode.COUPON_NOT_FOUND));

    assertThatThrownBy(() -> shopCouponCommandService.createShopCoupon(
        reissueCommand(COUPON_UUID)))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(CouponErrorCode.COUPON_NOT_FOUND));
    verify(shopCouponRepository, never()).save(any());
  }

  @Test
  void coupon_id와_할인_조건을_함께_보내면_400을_반환하고_아무것도_저장하지_않는다() {
    ShopCouponCreateCommand command = withDiscountAndCouponId();

    assertThatThrownBy(() -> shopCouponCommandService.createShopCoupon(command))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(CommonErrorCode.INVALID_INPUT));
    verify(couponCommandService, never()).createCoupon(any());
    verify(shopCouponRepository, never()).save(any());
  }

  @Test
  void coupon_id와_할인_조건이_모두_없으면_400을_반환한다() {
    ShopCouponCreateCommand command = reissueCommand(null);

    assertThatThrownBy(() -> shopCouponCommandService.createShopCoupon(command))
        .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode())
            .isEqualTo(CommonErrorCode.INVALID_INPUT));
    verify(couponCommandService, never()).createCoupon(any());
  }

  private ShopCouponCreateCommand newCouponCommand() {
    return new ShopCouponCreateCommand(SHOP_ID, null, "겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20"), new BigDecimal("5000"),
        new BigDecimal("30000"), CouponType.GENERAL, null, 500, 1, START, END);
  }

  private ShopCouponCreateCommand reissueCommand(UUID couponUuid) {
    return new ShopCouponCreateCommand(SHOP_ID, couponUuid, null, null, null, null, null, null,
        null, CouponType.LIVE, 1000, 100, 1, START, END);
  }

  private ShopCouponCreateCommand withDiscountAndCouponId() {
    return new ShopCouponCreateCommand(SHOP_ID, COUPON_UUID, "겨울 니트 20% 할인", null,
        DiscountType.PERCENT, null, new BigDecimal("20"), null, null, CouponType.GENERAL, null,
        500, 1, START, END);
  }

  private CouponResult coupon(UUID couponUuid) {
    return new CouponResult(couponUuid, "겨울 니트 20% 할인", "니트 전 상품",
        DiscountType.PERCENT, null, new BigDecimal("20"), new BigDecimal("5000"),
        new BigDecimal("30000"), NOW, NOW);
  }
}
