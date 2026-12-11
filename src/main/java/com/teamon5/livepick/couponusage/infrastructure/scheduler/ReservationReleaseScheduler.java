package com.teamon5.livepick.couponusage.infrastructure.scheduler;

import com.teamon5.livepick.couponusage.application.service.UserCouponUsageService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationReleaseScheduler {

  private final UserCouponUsageService userCouponUsageService;

  @Scheduled(fixedDelayString = "${coupon.reservation.release-delay-ms:60000}")
  public void releaseStaleReservations() {
    userCouponUsageService.releaseStaleReservations(LocalDateTime.now());
  }
}
