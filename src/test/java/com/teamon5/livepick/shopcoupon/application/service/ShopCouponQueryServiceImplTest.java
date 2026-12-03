package com.teamon5.livepick.shopcoupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.couponissue.application.service.UserCouponQueryService;
import com.teamon5.livepick.shopcoupon.application.dto.ClaimableShopCouponResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ShopCouponQueryServiceImplTest {

  private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 0, 0);
  private static final UUID SHOP_ID = UUID.randomUUID();

  private final ShopCouponRepository shopCouponRepository = mock(ShopCouponRepository.class);
  private final CouponQueryService couponQueryService = mock(CouponQueryService.class);
  private final UserCouponQueryService userCouponQueryService =
      mock(UserCouponQueryService.class);
  private final ShopCouponQueryService shopCouponQueryService = new ShopCouponQueryServiceImpl(
      shopCouponRepository, couponQueryService, userCouponQueryService);

  @Test
  void 받을_수_있는_쿠폰은_활성_일반_발급_중_발행에_쿠폰_정보와_소진_받음_여부를_붙여_반환한다() {
    UUID userId = UUID.randomUUID();
    ShopCoupon claimed = shopCoupon(1L, 10L, CouponType.GENERAL, null, 500, 120);
    ShopCoupon soldOut = shopCoupon(2L, 20L, CouponType.GENERAL, null, 100, 100);
    CouponResult couponA = coupon("쿠폰 A");
    CouponResult couponB = coupon("쿠폰 B");
    given(shopCouponRepository.findActiveByShop(SHOP_ID, CouponType.GENERAL,
        ShopCouponStatus.ISSUING)).willReturn(List.of(claimed, soldOut));
    given(couponQueryService.getCouponsByIds(List.of(10L, 20L)))
        .willReturn(Map.of(10L, couponA, 20L, couponB));
    given(userCouponQueryService.getClaimedShopCouponIds(userId, List.of(1L, 2L)))
        .willReturn(Set.of(1L));

    List<ClaimableShopCouponResult> result =
        shopCouponQueryService.getClaimableShopCoupons(SHOP_ID, userId);

    assertThat(result).extracting(ClaimableShopCouponResult::shopCouponUuid)
        .containsExactly(claimed.getShopCouponUuid(), soldOut.getShopCouponUuid());
    assertThat(result).extracting(ClaimableShopCouponResult::coupon)
        .containsExactly(couponA, couponB);
    assertThat(result).extracting(ClaimableShopCouponResult::claimed)
        .containsExactly(true, false);
    assertThat(result).extracting(ClaimableShopCouponResult::soldOut)
        .containsExactly(false, true);
    assertThat(result.get(0).endAt()).isEqualTo(START.plusDays(1));
  }

  @Test
  void 비로그인이면_모든_발행을_받지_않은_것으로_반환한다() {
    given(shopCouponRepository.findActiveByShop(SHOP_ID, CouponType.GENERAL,
        ShopCouponStatus.ISSUING))
        .willReturn(List.of(shopCoupon(1L, 10L, CouponType.GENERAL, null, null, 0)));
    given(couponQueryService.getCouponsByIds(List.of(10L)))
        .willReturn(Map.of(10L, coupon("쿠폰 A")));
    given(userCouponQueryService.getClaimedShopCouponIds(null, List.of(1L)))
        .willReturn(Set.of());

    List<ClaimableShopCouponResult> result =
        shopCouponQueryService.getClaimableShopCoupons(SHOP_ID, null);

    assertThat(result).singleElement()
        .satisfies(item -> {
          assertThat(item.claimed()).isFalse();
          assertThat(item.soldOut()).isFalse();
        });
  }

  @Test
  void 발행_목록에_각_발행이_참조하는_쿠폰_정보를_붙여_반환한다() {
    ShopCoupon first = shopCoupon(1L, 10L);
    ShopCoupon second = shopCoupon(2L, 20L);
    ShopCoupon sameCoupon = shopCoupon(3L, 10L);
    CouponResult couponA = coupon("쿠폰 A");
    CouponResult couponB = coupon("쿠폰 B");
    given(shopCouponRepository.searchByShop(SHOP_ID, CouponType.LIVE, ShopCouponStatus.ISSUING,
        1, 10)).willReturn(PageResult.of(List.of(first, second, sameCoupon), 1, 10, 13));
    given(couponQueryService.getCouponsByIds(List.of(10L, 20L, 10L)))
        .willReturn(Map.of(10L, couponA, 20L, couponB));

    PageResult<ShopCouponSummaryResult> result = shopCouponQueryService.getShopCoupons(
        new ShopCouponSearchCondition(SHOP_ID, CouponType.LIVE, ShopCouponStatus.ISSUING, 1,
            10));

    assertThat(result.content()).extracting(ShopCouponSummaryResult::shopCouponUuid)
        .containsExactly(first.getShopCouponUuid(), second.getShopCouponUuid(),
            sameCoupon.getShopCouponUuid());
    assertThat(result.content()).extracting(ShopCouponSummaryResult::coupon)
        .containsExactly(couponA, couponB, couponA);
    assertThat(result.content().get(0).status()).isEqualTo(ShopCouponStatus.ISSUING);
    assertThat(result.page()).isEqualTo(1);
    assertThat(result.size()).isEqualTo(10);
    assertThat(result.totalElements()).isEqualTo(13);
  }

  @Test
  void 참조하는_쿠폰이_없으면_COUPON_NOT_FOUND_예외() {
    given(shopCouponRepository.searchByShop(SHOP_ID, null, null, 0, 20))
        .willReturn(PageResult.of(List.of(shopCoupon(1L, 10L)), 0, 20, 1));
    given(couponQueryService.getCouponsByIds(List.of(10L)))
        .willThrow(new BusinessException(CouponErrorCode.COUPON_NOT_FOUND));

    assertThatThrownBy(() -> shopCouponQueryService.getShopCoupons(
        new ShopCouponSearchCondition(SHOP_ID, null, null, 0, 20)))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(CouponErrorCode.COUPON_NOT_FOUND);
  }

  private ShopCoupon shopCoupon(Long id, Long couponId) {
    return shopCoupon(id, couponId, CouponType.LIVE, 0, 100, 5);
  }

  private ShopCoupon shopCoupon(Long id, Long couponId, CouponType couponType,
      Integer unlockViewerCount, Integer totalQuantity, int issuedQuantity) {
    return ShopCoupon.restore(id, UUID.randomUUID(), couponId, SHOP_ID, couponType,
        unlockViewerCount, totalQuantity, issuedQuantity, 1, START, START.plusDays(1), true,
        ShopCouponStatus.ISSUING, START, START, null);
  }

  private CouponResult coupon(String name) {
    return new CouponResult(UUID.randomUUID(), name, null, DiscountType.FIXED,
        new BigDecimal("3000.00"), null, null, BigDecimal.ZERO, START, START);
  }
}
