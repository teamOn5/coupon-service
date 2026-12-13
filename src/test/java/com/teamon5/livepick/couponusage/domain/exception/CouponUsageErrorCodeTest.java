package com.teamon5.livepick.couponusage.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.error.ErrorCode;
import com.msa.common.core.error.ErrorCodeValidator;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import com.teamon5.livepick.couponissue.domain.exception.CouponIssueErrorCode;
import com.teamon5.livepick.shopcoupon.domain.exception.ShopCouponErrorCode;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CouponUsageErrorCodeTest {

  @Test
  void 에러코드_형식과_중복이_없는지_검증한다() {
    ErrorCodeValidator.validate(CouponUsageErrorCode.values());
  }

  @Test
  void 서비스_안의_다른_에러코드와_코드가_겹치지_않는다() {
    List<ErrorCode> all = new ArrayList<>();
    all.addAll(List.of(CouponErrorCode.values()));
    all.addAll(List.of(CouponIssueErrorCode.values()));
    all.addAll(List.of(ShopCouponErrorCode.values()));
    all.addAll(List.of(CouponUsageErrorCode.values()));

    assertThat(all.stream().map(ErrorCode::code)).doesNotHaveDuplicates();
  }
}
