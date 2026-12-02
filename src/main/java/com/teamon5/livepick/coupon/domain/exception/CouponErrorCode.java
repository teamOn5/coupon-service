package com.teamon5.livepick.coupon.domain.exception;

import com.msa.common.core.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum CouponErrorCode implements ErrorCode {

  INVALID_COUPON_NAME("COUPON4000", HttpStatus.BAD_REQUEST, "쿠폰명은 1자 이상 100자 이하여야 합니다."),
  INVALID_COUPON_DESCRIPTION("COUPON4001", HttpStatus.BAD_REQUEST, "쿠폰 설명은 500자 이하여야 합니다."),
  INVALID_COUPON_DISCOUNT("COUPON4002", HttpStatus.BAD_REQUEST,
      "정액 할인은 할인 금액을, 정률 할인은 0 초과 100 이하의 할인율을 입력해야 합니다."
          + " 금액은 정수 10자리, 소수 2자리 이내여야 합니다."),
  INVALID_MINIMUM_ORDER_AMOUNT("COUPON4003", HttpStatus.BAD_REQUEST,
      "최소 주문 금액은 0 이상이고 정수 10자리, 소수 2자리 이내여야 합니다."),
  COUPON_NOT_FOUND("COUPON4040", HttpStatus.NOT_FOUND, "쿠폰을 찾을 수 없습니다.");

  private final String code;
  private final HttpStatus httpStatus;
  private final String message;

  CouponErrorCode(String code, HttpStatus httpStatus, String message) {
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
