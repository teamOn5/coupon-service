package com.teamon5.livepick.couponusage.application.service;

import com.teamon5.livepick.couponusage.application.dto.UserCouponReservationResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface UserCouponUsageService {

  UserCouponReservationResult reserve(UUID userCouponUuid, UUID userId, UUID shopId, UUID orderId,
      BigDecimal orderAmount, LocalDateTime now);
}
