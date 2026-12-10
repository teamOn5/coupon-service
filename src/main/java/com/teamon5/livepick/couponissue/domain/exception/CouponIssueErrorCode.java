package com.teamon5.livepick.couponissue.domain.exception;

import com.msa.common.core.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum CouponIssueErrorCode implements ErrorCode {

  INVALID_COUPON_SNAPSHOT("COUPON4008", HttpStatus.BAD_REQUEST,
      "쿠폰 스냅샷이 올바르지 않습니다. 쿠폰명은 1자 이상 100자 이하, 설명은 500자 이하여야 하고,"
          + " 할인 조건과 최소 주문 금액은 쿠폰 정책 규칙을 따라야 합니다."),
  INVALID_ISSUE_SOURCE("COUPON4009", HttpStatus.BAD_REQUEST,
      "발급 경로는 필수입니다. 라이브 발급은 라이브 ID가 있어야 하고, 일반 발급은 라이브 ID를 둘 수 없습니다."),
  INVALID_EXPIRES_AT("COUPON40010", HttpStatus.BAD_REQUEST, "만료 시각은 발급 시각보다 뒤여야 합니다."),
  INVALID_USER_COUPON_STATUS("COUPON40011", HttpStatus.BAD_REQUEST,
      "사용자 쿠폰 상태와 주문 정보가 맞지 않습니다."),
  ISSUE_SOURCE_MISMATCH("COUPON40016", HttpStatus.BAD_REQUEST,
      "발급 경로와 라이브 정보, 쿠폰 종류가 맞지 않습니다."),
  CLAIM_LIMIT_EXCEEDED("COUPON4090", HttpStatus.CONFLICT, "이미 받은 쿠폰입니다."),
  CLAIM_LOCK_BUSY("COUPON4092", HttpStatus.CONFLICT,
      "요청이 몰려 쿠폰을 받지 못했습니다. 잠시 후 다시 시도해 주세요.");

  private final String code;
  private final HttpStatus httpStatus;
  private final String message;

  CouponIssueErrorCode(String code, HttpStatus httpStatus, String message) {
    this.code = code;
    this.httpStatus = httpStatus;
    this.message = message;
  }

  @Override
  public HttpStatus status() {
    return httpStatus;
  }

  @Override
  public String code() {
    return code;
  }

  @Override
  public String message() {
    return message;
  }
}
