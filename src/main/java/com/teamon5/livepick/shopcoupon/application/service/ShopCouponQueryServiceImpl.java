package com.teamon5.livepick.shopcoupon.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.service.CouponQueryService;
import com.teamon5.livepick.couponissue.application.service.UserCouponQueryService;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.AdminShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.application.dto.ClaimableShopCouponResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponClaimTarget;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponDetailResult;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponIssueTarget;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSearchCondition;
import com.teamon5.livepick.shopcoupon.application.dto.ShopCouponSummaryResult;
import com.teamon5.livepick.shopcoupon.domain.enums.CouponType;
import com.teamon5.livepick.shopcoupon.domain.enums.ShopCouponStatus;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import com.teamon5.livepick.shopcoupon.domain.model.ShopCoupon;
import com.teamon5.livepick.shopcoupon.domain.repository.ShopCouponRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopCouponQueryServiceImpl implements ShopCouponQueryService {

  private final ShopCouponRepository shopCouponRepository;
  private final CouponQueryService couponQueryService;
  private final UserCouponQueryService userCouponQueryService;

  @Override
  public PageResult<ShopCouponSummaryResult> getShopCoupons(ShopCouponSearchCondition condition) {
    PageResult<ShopCoupon> shopCoupons = shopCouponRepository.searchByShop(condition.shopId(),
        condition.couponType(), condition.status(), condition.page(), condition.size());
    Map<Long, CouponResult> coupons = couponQueryService.getCouponsByIds(
        shopCoupons.content().stream().map(ShopCoupon::getCouponId).toList());
    return shopCoupons.map(shopCoupon ->
        ShopCouponSummaryResult.of(shopCoupon, coupons.get(shopCoupon.getCouponId())));
  }

  // 키워드는 쿠폰 도메인에서 쿠폰 ID로 바꿔 발행 조회에 넘긴다. 일치하는 쿠폰이 없으면 발행 조회 없이 빈 결과를 낸다.
  @Override
  public PageResult<AdminShopCouponSummaryResult> getAdminShopCoupons(
      AdminShopCouponSearchCondition condition) {
    List<Long> couponIds = condition.keyword() == null ? null
        : couponQueryService.getCouponIdsByKeyword(condition.keyword());
    if (couponIds != null && couponIds.isEmpty()) {
      return PageResult.of(List.of(), condition.page(), condition.size(), 0);
    }
    PageResult<ShopCoupon> shopCoupons = shopCouponRepository.searchAll(condition.shopId(),
        condition.couponType(), condition.status(), couponIds, condition.includeDeleted(),
        condition.page(), condition.size());
    Map<Long, CouponResult> coupons = couponQueryService.getCouponsByIds(
        shopCoupons.content().stream().map(ShopCoupon::getCouponId).toList());
    return shopCoupons.map(shopCoupon ->
        AdminShopCouponSummaryResult.of(shopCoupon, coupons.get(shopCoupon.getCouponId())));
  }

  @Override
  public ShopCouponDetailResult getShopCoupon(UUID shopId, UUID shopCouponUuid) {
    ShopCoupon shopCoupon = findShopCoupon(shopCouponUuid);
    validateShop(shopCoupon, shopId);
    return toDetail(shopCoupon);
  }

  // 서버 간 호출용이라 쇼핑몰 소유 여부는 호출한 서비스가 판단한다.
  @Override
  public ShopCouponDetailResult getShopCoupon(UUID shopCouponUuid) {
    return toDetail(findShopCoupon(shopCouponUuid));
  }

  @Override
  public ShopCouponClaimTarget getClaimTarget(UUID shopCouponUuid, LocalDateTime now) {
    ShopCoupon shopCoupon = findShopCoupon(shopCouponUuid);
    shopCoupon.validateClaimableAt(now);
    return ShopCouponClaimTarget.of(shopCoupon);
  }

  // 삭제된 쿠폰은 404가 아니라 발급 불가(COUPON40013)로 응답해야 해서 삭제 필터 없이 찾는다.
  @Override
  public ShopCouponIssueTarget getIssueTarget(UUID shopCouponUuid, LocalDateTime now) {
    ShopCoupon shopCoupon = shopCouponRepository.findByShopCouponUuid(shopCouponUuid)
        .orElseThrow(() -> new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND));
    shopCoupon.validateIssuableAt(now);
    return ShopCouponIssueTarget.of(shopCoupon);
  }

  private ShopCouponDetailResult toDetail(ShopCoupon shopCoupon) {
    CouponResult coupon = couponQueryService.getCouponsByIds(List.of(shopCoupon.getCouponId()))
        .get(shopCoupon.getCouponId());
    return ShopCouponDetailResult.of(shopCoupon, coupon);
  }

  private ShopCoupon findShopCoupon(UUID shopCouponUuid) {
    return shopCouponRepository.findByShopCouponUuid(shopCouponUuid)
        .filter(shopCoupon -> !shopCoupon.isDeleted())
        .orElseThrow(() -> new BusinessException(ShopCouponErrorCode.SHOP_COUPON_NOT_FOUND));
  }

  private void validateShop(ShopCoupon shopCoupon, UUID shopId) {
    if (!shopCoupon.belongsTo(shopId)) {
      throw new BusinessException(ShopCouponErrorCode.SHOP_COUPON_FORBIDDEN);
    }
  }

  // LIVE 쿠폰은 라이브 접속자 수 조건을 채워야 공개되므로, 쇼핑몰 목록에는 GENERAL만 노출한다.
  @Override
  public List<ClaimableShopCouponResult> getClaimableShopCoupons(UUID shopId, UUID userId) {
    List<ShopCoupon> shopCoupons = shopCouponRepository.findActiveByShop(shopId,
        CouponType.GENERAL, ShopCouponStatus.ISSUING);
    Map<Long, CouponResult> coupons = couponQueryService.getCouponsByIds(
        shopCoupons.stream().map(ShopCoupon::getCouponId).toList());
    Set<Long> claimedIds = userCouponQueryService.getClaimedShopCouponIds(userId,
        shopCoupons.stream().map(ShopCoupon::getId).toList());
    return shopCoupons.stream()
        .map(shopCoupon -> ClaimableShopCouponResult.of(shopCoupon,
            coupons.get(shopCoupon.getCouponId()), claimedIds.contains(shopCoupon.getId())))
        .toList();
  }
}
