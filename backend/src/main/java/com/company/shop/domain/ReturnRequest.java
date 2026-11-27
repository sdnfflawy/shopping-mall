package com.company.shop.domain;

import java.util.List;

/** 고객 반품 신청 (반품 팝업 / 반품 배송비 결제 페이지에서 보냄) */
public class ReturnRequest {

    private List<Long> itemIds;       // 반품할 주문상품(item_id) 목록. 1개 이상
    private String reasonType;        // DEFECT / WRONG_ITEM / DAMAGED / CHANGE_MIND
    private String content;           // 단순변심이 아니면 필수
    private List<String> images;      // 단순변심이 아니면 1장 이상 필수 (/uploads/...)
    private String feeDepositBank;    // 단순변심: 반품 배송비 입금계좌
    private String feeDepositorName;  // 단순변심: 반품 배송비 입금자명

    public List<Long> getItemIds() { return itemIds; }
    public void setItemIds(List<Long> itemIds) { this.itemIds = itemIds; }
    public String getReasonType() { return reasonType; }
    public void setReasonType(String reasonType) { this.reasonType = reasonType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public String getFeeDepositBank() { return feeDepositBank; }
    public void setFeeDepositBank(String feeDepositBank) { this.feeDepositBank = feeDepositBank; }
    public String getFeeDepositorName() { return feeDepositorName; }
    public void setFeeDepositorName(String feeDepositorName) { this.feeDepositorName = feeDepositorName; }

}
