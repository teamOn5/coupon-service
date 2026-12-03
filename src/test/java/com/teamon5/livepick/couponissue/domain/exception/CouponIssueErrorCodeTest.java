package com.teamon5.livepick.couponissue.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.msa.common.core.error.ErrorCode;
import com.msa.common.core.error.ErrorCodeValidator;
import com.teamon5.livepick.coupon.domain.exception.CouponErrorCode;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CouponIssueErrorCodeTest {

  @Test
  void 에러코드_형식과_중복이_없는지_검증한다() {
    ErrorCodeValidator.validate(CouponIssueErrorCode.values());
  }

  @Test
  void 서비스_안의_다른_에러코드와_코드가_겹치지_않는다() {
    Stream<ErrorCode> all = Stream.concat(Arrays.stream(CouponErrorCode.values()),
        Arrays.stream(CouponIssueErrorCode.values()));

    assertThat(all.map(ErrorCode::code)).doesNotHaveDuplicates();
  }
}
