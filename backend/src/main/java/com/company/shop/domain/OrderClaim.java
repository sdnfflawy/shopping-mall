package com.company.shop.domain;

import java.util.List;

/** 주문 취소/반품 신청 (SHOP_ORDER_CLAIM) */
public class OrderClaim {

    private Long claimId;
    private Long orderId;
    private String claimType;        // CANCEL 취소(결제 후) / RETURN 반품
    private String reasonType;       // DEFECT 제품불량 / WRONG_ITEM 오배송 / DAMAGED 파손 / CHANGE_MIND 단순변심
    private String content;
    private Long refundAmount;
    private String refundBank;
    private String refundAccount;
    private String refundHolder;
    private Long returnFee;
    private String feePayMethod;
    private String feeDepositBank;
    private String feeDepositorName;
    private String reqDt;
    private String doneDt;
    private String rejectReason;     // 반품불가 사유
    private String rejectDt;
    private List<String> images;     // SHOP_ORDER_CLAIM_IMAGE.image_path 목록
    private List<OrderItem> items;   // 이 신청서로 반품한 상품들 (취소 신청은 빈 목록)

    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getClaimType() { return claimType; }
    public void setClaimType(String claimType) { this.claimType = claimType; }
    public String getReasonType() { return reasonType; }
    public void setReasonType(String reasonType) { this.reasonType = reasonType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getRefundAmount() { return refundAmount; }
    public void setRefundAmount(Long refundAmount) { this.refundAmount = refundAmount; }
    public String getRefundBank() { return refundBank; }
    public void setRefundBank(String refundBank) { this.refundBank = refundBank; }
    public String getRefundAccount() { return refundAccount; }
    public void setRefundAccount(String refundAccount) { this.refundAccount = refundAccount; }
    public String getRefundHolder() { return refundHolder; }
    public void setRefundHolder(String refundHolder) { this.refundHolder = refundHolder; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public String getRejectDt() { return rejectDt; }
    public void setRejectDt(String rejectDt) { this.rejectDt = rejectDt; }
    public Long getReturnFee() { return returnFee; }
    public void setReturnFee(Long returnFee) { this.returnFee = returnFee; }
    public String getFeePayMethod() { return feePayMethod; }
    public void setFeePayMethod(String feePayMethod) { this.feePayMethod = feePayMethod; }
    public String getFeeDepositBank() { return feeDepositBank; }
    public void setFeeDepositBank(String feeDepositBank) { this.feeDepositBank = feeDepositBank; }
    public String getFeeDepositorName() { return feeDepositorName; }
    public void setFeeDepositorName(String feeDepositorName) { this.feeDepositorName = feeDepositorName; }
    public String getReqDt() { return reqDt; }
    public void setReqDt(String reqDt) { this.reqDt = reqDt; }
    public String getDoneDt() { return doneDt; }
    public void setDoneDt(String doneDt) { this.doneDt = doneDt; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

}
