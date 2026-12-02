package com.teamon5.livepick.coupon.infrastructure.mysql.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.coupon.domain.enums.DiscountType;
import com.teamon5.livepick.coupon.domain.model.Coupon;
import com.teamon5.livepick.coupon.infrastructure.mysql.entity.CouponEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CouponEntityMapperTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 9, 0);

  @Test
  void 쿠폰을_엔티티로_변환하면_모든_필드가_옮겨진다() {
    Coupon coupon = Coupon.create("정률 쿠폰", "설명", DiscountType.PERCENT, null,
        new BigDecimal("15"), new BigDecimal("5000"), new BigDecimal("10000"));

    CouponEntity entity = CouponEntityMapper.toEntity(coupon);

    assertThat(entity.getId()).isNull();
    assertThat(entity.getCouponUuid()).isEqualTo(coupon.getCouponUuid());
    assertThat(entity.getName()).isEqualTo("정률 쿠폰");
    assertThat(entity.getDescription()).isEqualTo("설명");
    assertThat(entity.getDiscountType()).isEqualTo(DiscountType.PERCENT);
    assertThat(entity.getDiscountAmount()).isNull();
    assertThat(entity.getDiscountRate()).isEqualTo(new BigDecimal("15"));
    assertThat(entity.getMaxDiscountAmount()).isEqualTo(new BigDecimal("5000"));
    assertThat(entity.getMinimumOrderAmount()).isEqualTo(new BigDecimal("10000"));
    assertThat(entity.getCreatedAt()).isNull();
    assertThat(entity.getUpdatedAt()).isNull();
  }

  @Test
  void 엔티티를_도메인으로_복원하면_id와_일시가_유지된다() {
    CouponEntity entity = new CouponEntity(5L, UUID.randomUUID(), "정액 쿠폰", null,
        DiscountType.FIXED, new BigDecimal("3000.00"), null, null, new BigDecimal("0.00"), NOW,
        NOW.plusHours(1));

    Coupon coupon = CouponEntityMapper.toDomain(entity);

    assertThat(coupon.getId()).isEqualTo(5L);
    assertThat(coupon.getCouponUuid()).isEqualTo(entity.getCouponUuid());
    assertThat(coupon.getDiscountType()).isEqualTo(DiscountType.FIXED);
    assertThat(coupon.getDiscountAmount()).isEqualTo(new BigDecimal("3000.00"));
    assertThat(coupon.getCreatedAt()).isEqualTo(NOW);
    assertThat(coupon.getUpdatedAt()).isEqualTo(NOW.plusHours(1));
  }
}
