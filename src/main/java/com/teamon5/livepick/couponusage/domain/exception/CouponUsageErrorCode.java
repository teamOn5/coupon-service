package com.teamon5.livepick.couponusage.domain.exception;

import com.msa.common.core.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum CouponUsageErrorCode implements ErrorCode {

  USER_COUPON_NOT_FOUND("COUPON4042", HttpStatus.NOT_FOUND, "쿠폰을 찾을 수 없습니다."),
  USER_COUPON_FORBIDDEN("COUPON4031", HttpStatus.FORBIDDEN, "쿠폰 주인이 아닙니다."),
  USER_COUPON_SHOP_MISMATCH("COUPON40017", HttpStatus.BAD_REQUEST,
      "주문 쇼핑몰과 쿠폰 쇼핑몰이 다릅니다."),
  USER_COUPON_EXPIRED("COUPON40018", HttpStatus.BAD_REQUEST, "만료된 쿠폰입니다."),
  MIN_ORDER_AMOUNT_NOT_MET("COUPON40019", HttpStatus.BAD_REQUEST,
      "최소 주문 금액을 채우지 못해 쿠폰을 사용할 수 없습니다."),
  USER_COUPON_ALREADY_USED("COUPON4093", HttpStatus.CONFLICT, "이미 사용된 쿠폰입니다."),
  USER_COUPON_RESERVED_BY_OTHER_ORDER("COUPON4094", HttpStatus.CONFLICT,
      "다른 주문에서 예약 중인 쿠폰입니다."),
  USER_COUPON_NOT_RESERVED("COUPON4095", HttpStatus.CONFLICT, "주문에 예약된 쿠폰이 아닙니다.");

  private final String code;
  private final HttpStatus httpStatus;
  private final String message;

  CouponUsageErrorCode(String code, HttpStatus httpStatus, String message) {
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
