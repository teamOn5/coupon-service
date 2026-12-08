package com.teamon5.livepick.shopcoupon.presentation.controller.docs;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponCreateRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponDetailResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSearchRequest;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponSummaryResponse;
import com.teamon5.livepick.shopcoupon.presentation.dto.ShopCouponUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "Seller Shop Coupon", description = "판매자 쇼핑몰 쿠폰 API")
public interface SellerShopCouponControllerDocs {

  @Operation(summary = "쇼핑몰 쿠폰 발행",
      description = "새 쿠폰은 할인 조건과 발행 조건을 함께 보내 쿠폰과 발행을 한 번에 만든다."
          + " 기존 쿠폰은 coupon_id와 발행 조건만 보내 발행만 추가한다."
          + " coupon_id와 할인 조건은 둘 중 하나만 보내야 한다."
          + " 쇼핑몰 관리자 권한이 필요하다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
          description = "발행 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "coupon_id와 할인 조건 동시 전달 또는 누락, 발행 기간 오류, 유효성 검사 실패"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "쇼핑몰 관리자가 아님 (COMMON4030), 다른 쇼핑몰의 쿠폰을 다시 발행 (COUPON4030)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "coupon_id에 해당하는 쿠폰 없음 (COUPON4040)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502",
          description = "쇼핑몰 서비스 권한 확인 실패 (COMMON5020)")
  })
  ResponseEntity<ApiResponse<ShopCouponDetailResponse>> createShopCoupon(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @Parameter(description = "요청자 사용자 ID (X-User-Id)", required = true) UUID userId,
      ShopCouponCreateRequest request);

  @Operation(summary = "내 쿠폰 수정",
      description = "보낸 필드만 수정한다. 쿠폰명·설명은 신규 발급분부터 반영되고, 이미 받은 사용자 쿠폰은 발급 당시 이름을 유지한다."
          + " 발급 수량은 발급된 수량 이상, 인당 제한은 늘리기만 가능하다."
          + " 시작 시각은 발급 시작 전에만, 종료 시각은 발급 중에는 연장만 가능하다."
          + " 할인 조건과 쿠폰 타입, 공개 조건 접속자 수는 수정할 수 없다. 쇼핑몰 관리자 권한이 필요하다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "수정 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "유효성 검사 실패 (COMMON4000), 수정 불가 항목 전달 (COUPON40014),"
              + " 수정 규칙 위반 (COUPON40015)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "쇼핑몰 관리자가 아님 (COMMON4030), 다른 쇼핑몰의 발행 (COUPON4030)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "발행 없음, 삭제된 발행 포함 (COUPON4041)")
  })
  ResponseEntity<ApiResponse<ShopCouponDetailResponse>> updateShopCouponDetails(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @Parameter(description = "요청자 사용자 ID (X-User-Id)", required = true) UUID userId,
      @Parameter(description = "발행 ID (UUID)", required = true) UUID shopCouponId,
      ShopCouponUpdateRequest request);

  @Operation(summary = "내 쿠폰 삭제",
      description = "발행을 soft delete 한다. 삭제 뒤에는 새로 받을 수 없고, 이미 받은 사용자 쿠폰은 만료일까지 쓸 수 있다."
          + " 쿠폰 정책은 남긴다. 쇼핑몰 오너만 삭제할 수 있다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "삭제 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "쇼핑몰 오너가 아님 (COMMON4030), 다른 쇼핑몰의 발행 (COUPON4030)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "발행 없음, 이미 삭제된 발행 포함 (COUPON4041)")
  })
  ResponseEntity<ApiResponse<Void>> deleteShopCoupon(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @Parameter(description = "요청자 사용자 ID (X-User-Id)", required = true) UUID userId,
      @Parameter(description = "발행 ID (UUID)", required = true) UUID shopCouponId);

  @Operation(summary = "내 쿠폰 목록 조회",
      description = "쇼핑몰에 발행한 쿠폰을 최신순으로 조회한다. 삭제된 발행은 제외한다."
          + " 쿠폰 타입(GENERAL, LIVE)과 상태(SCHEDULED, ISSUING, ENDED, INACTIVE)로 거를 수 있다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "쇼핑몰 ID 형식 오류 (COMMON4001), 잘못된 조회 조건 (COMMON4000)")
  })
  ResponseEntity<ApiResponse<PageResult<ShopCouponSummaryResponse>>> getShopCoupons(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @ParameterObject ShopCouponSearchRequest request);

  @Operation(summary = "쇼핑몰 쿠폰 상세 조회",
      description = "쇼핑몰에 발행한 쿠폰의 할인 규칙, 발행 조건, 현재 발급 수량과 상태를 조회한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "쇼핑몰 ID 또는 발행 ID 형식 오류 (COMMON4001)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "다른 쇼핑몰의 발행 (COUPON4030)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "발행 없음, 삭제된 발행 포함 (COUPON4041)")
  })
  ResponseEntity<ApiResponse<ShopCouponDetailResponse>> getShopCoupon(
      @Parameter(description = "쇼핑몰 ID (UUID)", required = true) UUID shopId,
      @Parameter(description = "발행 ID (UUID)", required = true) UUID shopCouponId);
}
