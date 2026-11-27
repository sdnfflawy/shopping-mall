package com.company.shop.domain;

/** 관리자 주문 처리 요청 (상태 변경 / 송장 수정 / 반품불가) */
public class AdminOrderRequest {

    private String status;      // 바꿀 상태
    private String expected;    // 관리자 화면에 보이던 "현재 상태" (그 사이 고객이 바꿨는지 확인용)
    private String courier;     // 배송중으로 바꿀 때 필수
    private String trackingNo;
    private String reason;      // 반품불가 사유

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getExpected() { return expected; }
    public void setExpected(String expected) { this.expected = expected; }
    public String getCourier() { return courier; }
    public void setCourier(String courier) { this.courier = courier; }
    public String getTrackingNo() { return trackingNo; }
    public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

}
