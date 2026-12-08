package com.teamon5.livepick.shopcoupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.coupon.application.dto.CouponCreateCommand;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponCommandService;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponCreateCommand;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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
  private final CouponCommandService couponCommandService = mock(CouponCommandService.class);
  private final CouponQueryService couponQueryService = mock(CouponQueryService.class);
  private final ShopCouponCommandService shopCouponCommandService =
      new ShopCouponCommandServiceImpl(shopCouponRepository, couponCommandService,
          couponQueryService);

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
