package com.company.shop.domain;

import java.util.List;

public class Order {

    private Long orderId;
    private String orderNo;
    private String memberId;
    private String buyerName;
    private String orderDt;
    private Long totalAmount;
    private Long shippingFee;
    private Long payAmount;
    private String payMethod;
    private String orderStatus;
    private String depositorName;
    private String depositBank;
    private String paidDt;
    private String shippedDt;
    private String deliveredDt;
    private String purchaseConfirmYn;       // 구매확정 Y/N
    private String confirmDt;
    private String returnDeadline;          // (계산값) 반품 가능 기한 = 배송완료 + 7일
    private Boolean returnable;             // (계산값) 지금 반품 신청 가능한지
    private String cancelDt;
    private String receiverName;
    private String receiverPhone;
    private String receiverEmail;
    private String zip;
    private String addr;
    private String addrDetail;
    private String deliveryMsg;
    private String courier;
    private String trackingNo;
    private String firstName;
    private Integer itemCount;
    private String productSummary;
    private List<OrderItem> items;
    private List<OrderClaim> claims;        // 취소/반품 신청서 목록 (오래된 순)
    private Integer returnedCount;          // 반품완료된 상품 줄 수 (부분반품 표시용)
    private String memberRefundBank;        // (관리자 화면용) 회원의 현재 환불계좌
    private String memberRefundAccount;
    private String memberRefundHolder;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }
    public String getOrderDt() { return orderDt; }
    public void setOrderDt(String orderDt) { this.orderDt = orderDt; }
    public Long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Long totalAmount) { this.totalAmount = totalAmount; }
    public Long getShippingFee() { return shippingFee; }
    public void setShippingFee(Long shippingFee) { this.shippingFee = shippingFee; }
    public Long getPayAmount() { return payAmount; }
    public void setPayAmount(Long payAmount) { this.payAmount = payAmount; }
    public String getPayMethod() { return payMethod; }
    public void setPayMethod(String payMethod) { this.payMethod = payMethod; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public String getDepositorName() { return depositorName; }
    public void setDepositorName(String depositorName) { this.depositorName = depositorName; }
    public String getDepositBank() { return depositBank; }
    public void setDepositBank(String depositBank) { this.depositBank = depositBank; }
    public String getPaidDt() { return paidDt; }
    public void setPaidDt(String paidDt) { this.paidDt = paidDt; }
    public String getShippedDt() { return shippedDt; }
    public void setShippedDt(String shippedDt) { this.shippedDt = shippedDt; }
    public String getDeliveredDt() { return deliveredDt; }
    public void setDeliveredDt(String deliveredDt) { this.deliveredDt = deliveredDt; }
    public String getPurchaseConfirmYn() { return purchaseConfirmYn; }
    public void setPurchaseConfirmYn(String purchaseConfirmYn) { this.purchaseConfirmYn = purchaseConfirmYn; }
    public String getConfirmDt() { return confirmDt; }
    public void setConfirmDt(String confirmDt) { this.confirmDt = confirmDt; }
    public String getReturnDeadline() { return returnDeadline; }
    public void setReturnDeadline(String returnDeadline) { this.returnDeadline = returnDeadline; }
    public Boolean getReturnable() { return returnable; }
    public void setReturnable(Boolean returnable) { this.returnable = returnable; }
    public String getCancelDt() { return cancelDt; }
    public void setCancelDt(String cancelDt) { this.cancelDt = cancelDt; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }
    public String getReceiverEmail() { return receiverEmail; }
    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }
    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getAddrDetail() { return addrDetail; }
    public void setAddrDetail(String addrDetail) { this.addrDetail = addrDetail; }
    public String getDeliveryMsg() { return deliveryMsg; }
    public void setDeliveryMsg(String deliveryMsg) { this.deliveryMsg = deliveryMsg; }
    public String getCourier() { return courier; }
    public void setCourier(String courier) { this.courier = courier; }
    public String getTrackingNo() { return trackingNo; }
    public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
    public String getProductSummary() { return productSummary; }
    public void setProductSummary(String productSummary) { this.productSummary = productSummary; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public List<OrderClaim> getClaims() { return claims; }
    public void setClaims(List<OrderClaim> claims) { this.claims = claims; }
    public Integer getReturnedCount() { return returnedCount; }
    public void setReturnedCount(Integer returnedCount) { this.returnedCount = returnedCount; }
    public String getMemberRefundBank() { return memberRefundBank; }
    public void setMemberRefundBank(String memberRefundBank) { this.memberRefundBank = memberRefundBank; }
    public String getMemberRefundAccount() { return memberRefundAccount; }
    public void setMemberRefundAccount(String memberRefundAccount) { this.memberRefundAccount = memberRefundAccount; }
    public String getMemberRefundHolder() { return memberRefundHolder; }
    public void setMemberRefundHolder(String memberRefundHolder) { this.memberRefundHolder = memberRefundHolder; }
    
}