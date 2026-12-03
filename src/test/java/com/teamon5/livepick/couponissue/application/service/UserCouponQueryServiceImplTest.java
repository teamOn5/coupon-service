package com.teamon5.livepick.couponissue.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.teamon5.livepick.couponissue.domain.repository.UserCouponRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserCouponQueryServiceImplTest {

  private final UserCouponRepository userCouponRepository = mock(UserCouponRepository.class);
  private final UserCouponQueryService userCouponQueryService =
      new UserCouponQueryServiceImpl(userCouponRepository);

  @Test
  void 사용자가_받은_발행_ID만_반환한다() {
    UUID userId = UUID.randomUUID();
    given(userCouponRepository.findIssuedShopCouponIds(userId, List.of(1L, 2L, 3L)))
        .willReturn(List.of(1L, 3L));

    assertThat(userCouponQueryService.getClaimedShopCouponIds(userId, List.of(1L, 2L, 3L)))
        .containsExactlyInAnyOrder(1L, 3L);
  }

  @Test
  void 사용자가_없으면_조회하지_않고_빈_값을_반환한다() {
    assertThat(userCouponQueryService.getClaimedShopCouponIds(null, List.of(1L))).isEmpty();

    verifyNoInteractions(userCouponRepository);
  }

  @Test
  void 발행_ID_목록이_비어_있으면_조회하지_않고_빈_값을_반환한다() {
    assertThat(userCouponQueryService.getClaimedShopCouponIds(UUID.randomUUID(), List.of()))
        .isEmpty();

    verifyNoInteractions(userCouponRepository);
  }
}
