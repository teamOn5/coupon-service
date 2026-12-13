package com.teamon5.livepick.coupon.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.coupon.application.dto.CouponResult;
import com.teamon5.livepick.coupon.application.dto.CouponSearchCondition;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.domain.repository.CouponRepository;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CouponQueryServiceImpl implements CouponQueryService {

  private final CouponRepository couponRepository;

  @Override
  public CouponResult getCoupon(UUID couponUuid) {
    return couponRepository.findByCouponUuid(couponUuid)
        .map(CouponResult::from)
        .orElseThrow(() -> new BusinessException(CouponErrorCode.COUPON_NOT_FOUND,
            "couponUuid=" + couponUuid));
  }

  @Override
  public PageResult<CouponResult> getCoupons(CouponSearchCondition condition) {
    return couponRepository.search(condition.couponUuids(), condition.discountType(),
        condition.keyword(), condition.page(), condition.size()).map(CouponResult::from);
  }

  @Override
  public Long getCouponId(UUID couponUuid) {
    return couponRepository.findByCouponUuid(couponUuid)
        .map(Coupon::getId)
        .orElseThrow(() -> new BusinessException(CouponErrorCode.COUPON_NOT_FOUND,
            "couponUuid=" + couponUuid));
  }

  @Override
  public List<Long> getCouponIdsByKeyword(String keyword) {
    return couponRepository.findAllByNameKeyword(keyword).stream()
        .map(Coupon::getId)
        .toList();
  }

  @Override
  public Map<Long, CouponResult> getCouponsByIds(Collection<Long> couponIds) {
    Set<Long> ids = Set.copyOf(couponIds);
    if (ids.isEmpty()) {
      return Map.of();
    }
    Map<Long, CouponResult> coupons = couponRepository.findAllByIds(ids).stream()
        .collect(Collectors.toMap(Coupon::getId, CouponResult::from));
    if (coupons.size() != ids.size()) {
      throw new BusinessException(CouponErrorCode.COUPON_NOT_FOUND,
          "couponIds=" + ids + ", found=" + coupons.keySet());
    }
    return coupons;
  }
}
