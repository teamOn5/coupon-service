package com.teamon5.livepick.shopcoupon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.couponissue.application.service.UserCouponQueryService;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.dto.ClaimableShopCouponResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

  @Test
  void 발행_상세에_발행_조건과_쿠폰_정보를_붙여_반환한다() {
    ShopCoupon shopCoupon = shopCoupon(1L, 10L, CouponType.GENERAL, null, 500, 120);
    CouponResult coupon = coupon("쿠폰 A");
    given(shopCouponRepository.findByShopCouponUuid(shopCoupon.getShopCouponUuid()))
        .willReturn(Optional.of(shopCoupon));
    given(couponQueryService.getCouponsByIds(List.of(10L))).willReturn(Map.of(10L, coupon));

    ShopCouponDetailResult result =
        shopCouponQueryService.getShopCoupon(SHOP_ID, shopCoupon.getShopCouponUuid());

    assertThat(result.shopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
    assertThat(result.shopId()).isEqualTo(SHOP_ID);
    assertThat(result.couponType()).isEqualTo(CouponType.GENERAL);
    assertThat(result.totalQuantity()).isEqualTo(500);
    assertThat(result.issuedQuantity()).isEqualTo(120);
    assertThat(result.soldOut()).isFalse();
    assertThat(result.perUserLimit()).isEqualTo(1);
    assertThat(result.active()).isTrue();
    assertThat(result.status()).isEqualTo(ShopCouponStatus.ISSUING);
    assertThat(result.createdAt()).isEqualTo(START);
    assertThat(result.coupon()).isEqualTo(coupon);
  }

  @Test
  void 발행이_없으면_SHOP_COUPON_NOT_FOUND_예외() {
    UUID shopCouponUuid = UUID.randomUUID();
    given(shopCouponRepository.findByShopCouponUuid(shopCouponUuid)).willReturn(Optional.empty());

    assertShopCouponError(() -> shopCouponQueryService.getShopCoupon(SHOP_ID, shopCouponUuid),
        ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND);
  }

  @Test
  void 삭제된_발행이면_SHOP_COUPON_NOT_FOUND_예외() {
    ShopCoupon deleted = ShopCoupon.restore(1L, UUID.randomUUID(), 10L, SHOP_ID,
        CouponType.GENERAL, null, null, 0, 1, START, START.plusDays(1), false,
        ShopCouponStatus.INACTIVE, START, START, START.plusHours(1));
    given(shopCouponRepository.findByShopCouponUuid(deleted.getShopCouponUuid()))
        .willReturn(Optional.of(deleted));

    assertShopCouponError(
        () -> shopCouponQueryService.getShopCoupon(SHOP_ID, deleted.getShopCouponUuid()),
        ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND);
  }

  @Test
  void 다른_쇼핑몰의_발행이면_SHOP_COUPON_FORBIDDEN_예외() {
    ShopCoupon shopCoupon = shopCoupon(1L, 10L);
    given(shopCouponRepository.findByShopCouponUuid(shopCoupon.getShopCouponUuid()))
        .willReturn(Optional.of(shopCoupon));

    assertShopCouponError(() -> shopCouponQueryService.getShopCoupon(UUID.randomUUID(),
        shopCoupon.getShopCouponUuid()), ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN);
  }

  @Test
  void 발급_수량이_모두_소진되면_상세에_소진으로_반환한다() {
    ShopCoupon shopCoupon = shopCoupon(1L, 10L, CouponType.LIVE, 1000, 100, 100);
    given(shopCouponRepository.findByShopCouponUuid(shopCoupon.getShopCouponUuid()))
        .willReturn(Optional.of(shopCoupon));
    given(couponQueryService.getCouponsByIds(List.of(10L)))
        .willReturn(Map.of(10L, coupon("쿠폰 A")));

    ShopCouponDetailResult result =
        shopCouponQueryService.getShopCoupon(SHOP_ID, shopCoupon.getShopCouponUuid());

    assertThat(result.soldOut()).isTrue();
  }

  @Test
  void 내부_상세_조회는_쇼핑몰을_확인하지_않고_발행_조건과_쿠폰_정보를_반환한다() {
    ShopCoupon shopCoupon = shopCoupon(1L, 10L, CouponType.LIVE, 1000, 100, 30);
    CouponResult coupon = coupon("쿠폰 A");
    given(shopCouponRepository.findByShopCouponUuid(shopCoupon.getShopCouponUuid()))
        .willReturn(Optional.of(shopCoupon));
    given(couponQueryService.getCouponsByIds(List.of(10L))).willReturn(Map.of(10L, coupon));

    ShopCouponDetailResult result =
        shopCouponQueryService.getShopCoupon(shopCoupon.getShopCouponUuid());

    assertThat(result.shopCouponUuid()).isEqualTo(shopCoupon.getShopCouponUuid());
    assertThat(result.shopId()).isEqualTo(SHOP_ID);
    assertThat(result.unlockViewerCount()).isEqualTo(1000);
    assertThat(result.soldOut()).isFalse();
    assertThat(result.coupon()).isEqualTo(coupon);
  }

  @Test
  void 내부_상세_조회에서_삭제된_발행이면_SHOP_COUPON_NOT_FOUND_예외() {
    ShopCoupon deleted = ShopCoupon.restore(1L, UUID.randomUUID(), 10L, SHOP_ID,
        CouponType.GENERAL, null, null, 0, 1, START, START.plusDays(1), false,
        ShopCouponStatus.INACTIVE, START, START, START.plusHours(1));
    given(shopCouponRepository.findByShopCouponUuid(deleted.getShopCouponUuid()))
        .willReturn(Optional.of(deleted));

    assertShopCouponError(() -> shopCouponQueryService.getShopCoupon(deleted.getShopCouponUuid()),
        ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND);
  }

  @Test
  void 관리자_조회에_키워드가_없으면_쿠폰_ID_조건_없이_발행을_조회한다() {
    ShopCoupon shopCoupon = shopCoupon(1L, 10L);
    given(shopCouponRepository.searchAll(null, null, null, null, false, 0, 20))
        .willReturn(PageResult.of(List.of(shopCoupon), 0, 20, 1));
    given(couponQueryService.getCouponsByIds(List.of(10L)))
        .willReturn(Map.of(10L, coupon("쿠폰 A")));

    PageResult<AdminShopCouponSummaryResult> result =
        shopCouponQueryService.getAdminShopCoupons(
            new AdminShopCouponSearchCondition(null, null, null, null, false, 0, 20));

    assertThat(result.content()).extracting(AdminShopCouponSummaryResult::shopCouponUuid)
        .containsExactly(shopCoupon.getShopCouponUuid());
    assertThat(result.content()).extracting(AdminShopCouponSummaryResult::shopId)
        .containsExactly(SHOP_ID);
    verify(couponQueryService, never()).getCouponIdsByKeyword(any());
  }

  @Test
  void 관리자_조회의_키워드에_맞는_쿠폰이_없으면_발행을_조회하지_않고_빈_결과를_반환한다() {
    given(couponQueryService.getCouponIdsByKeyword("없는 쿠폰")).willReturn(List.of());

    PageResult<AdminShopCouponSummaryResult> result =
        shopCouponQueryService.getAdminShopCoupons(new AdminShopCouponSearchCondition(
            SHOP_ID, null, null, "없는 쿠폰", false, 2, 10));

    assertThat(result.content()).isEmpty();
    assertThat(result.page()).isEqualTo(2);
    assertThat(result.size()).isEqualTo(10);
    assertThat(result.totalElements()).isZero();
    verifyNoInteractions(shopCouponRepository);
  }

  @Test
  void 관리자_조회의_키워드는_일치한_쿠폰_ID로_바꿔_발행을_조회하고_삭제_포함_여부를_넘긴다() {
    ShopCoupon deleted = ShopCoupon.restore(1L, UUID.randomUUID(), 10L, SHOP_ID,
        CouponType.GENERAL, null, 100, 3, 1, START, START.plusDays(1), true,
        ShopCouponStatus.INACTIVE, START, START, START.plusHours(1));
    given(couponQueryService.getCouponIdsByKeyword("니트")).willReturn(List.of(10L));
    given(shopCouponRepository.searchAll(SHOP_ID, CouponType.GENERAL, ShopCouponStatus.INACTIVE,
        List.of(10L), true, 0, 20))
        .willReturn(PageResult.of(List.of(deleted), 0, 20, 1));
    given(couponQueryService.getCouponsByIds(List.of(10L)))
        .willReturn(Map.of(10L, coupon("겨울 니트")));

    PageResult<AdminShopCouponSummaryResult> result =
        shopCouponQueryService.getAdminShopCoupons(new AdminShopCouponSearchCondition(
            SHOP_ID, CouponType.GENERAL, ShopCouponStatus.INACTIVE, "니트", true, 0, 20));

    assertThat(result.content()).singleElement()
        .satisfies(item -> {
          assertThat(item.deletedAt()).isEqualTo(START.plusHours(1));
          assertThat(item.coupon().name()).isEqualTo("겨울 니트");
        });
  }

  private void assertShopCouponError(Runnable action, ShopCouponErrorCode errorCode) {
    assertThatThrownBy(action::run)
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(errorCode);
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
