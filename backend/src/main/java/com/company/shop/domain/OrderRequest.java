package com.company.shop.domain;

import java.util.List;

public class OrderRequest {

    private List<OrderLine> items;
    private Boolean fromCart;
    private String receiverName;
    private String receiverPhone;
    private String receiverEmail;
    private String zip;
    private String addr;
    private String addrDetail;
    private String deliveryMsg;
    private String depositBank;
    private String depositorName;

    public List<OrderLine> getItems() { return items; }
    public void setItems(List<OrderLine> items) { this.items = items; }
    public Boolean getFromCart() { return fromCart; }
    public void setFromCart(Boolean fromCart) { this.fromCart = fromCart; }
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
    public String getDepositBank() { return depositBank; }
    public void setDepositBank(String depositBank) { this.depositBank = depositBank; }
    public String getDepositorName() { return depositorName; }
    public void setDepositorName(String depositorName) { this.depositorName = depositorName; }

}