package com.teamon5.livepick.shopcoupon.domain.exception;

import com.msa.common.core.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum ShopCouponErrorCode implements ErrorCode {

  INVALID_COUPON_TYPE("COUPON4004", HttpStatus.BAD_REQUEST,
      "쿠폰 타입은 필수입니다. 라이브 쿠폰은 0 이상의 공개 조건 접속자 수를 입력해야 하고,"
          + " 일반 쿠폰은 공개 조건을 둘 수 없습니다."),
  INVALID_ISSUE_QUANTITY("COUPON4005", HttpStatus.BAD_REQUEST,
      "총 발급 수량은 1 이상이어야 하고, 발급 수량은 0 이상 총 발급 수량 이하여야 합니다."),
  INVALID_PER_USER_LIMIT("COUPON4006", HttpStatus.BAD_REQUEST, "인당 발급 제한은 1 이상이어야 합니다."),
  INVALID_ISSUE_PERIOD("COUPON4007", HttpStatus.BAD_REQUEST, "발급 시작 시각은 종료 시각보다 앞서야 합니다."),
  LIVE_COUPON_NOT_CLAIMABLE("COUPON40012", HttpStatus.BAD_REQUEST,
      "라이브 쿠폰은 라이브에서만 받을 수 있습니다."),
  SHOP_COUPON_NOT_CLAIMABLE("COUPON40013", HttpStatus.BAD_REQUEST,
      "발급 기간이 아니거나 비활성화된 쿠폰입니다."),
  SHOP_COUPON_FORBIDDEN("COUPON4030", HttpStatus.FORBIDDEN, "해당 쇼핑몰의 쿠폰이 아닙니다."),
  SHOP_COUPON_NOT_FOUND("COUPON4041", HttpStatus.NOT_FOUND, "쿠폰을 찾을 수 없습니다."),
  SHOP_COUPON_SOLD_OUT("COUPON4091", HttpStatus.CONFLICT, "쿠폰 수량이 모두 소진되었습니다.");

  private final String code;
  private final HttpStatus httpStatus;
  private final String message;

  ShopCouponErrorCode(String code, HttpStatus httpStatus, String message) {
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
