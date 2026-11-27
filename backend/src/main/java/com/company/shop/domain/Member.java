package com.company.shop.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Member {

    private String memberId;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // 응답(JSON)에는 절대 포함되지 않음
    private String password;
    private String name;
    private String carrier;
    private String phone;
    private String email;
    private String zip;
    private String addr;
    private String addrDetail;
    private String refundBank;      // 환불계좌 은행 (선택, 내정보수정에서 입력)
    private String refundAccount;   // 환불계좌 번호
    private String refundHolder;    // 환불계좌 예금주
    private String role;
    private String status;
    private String regDt;
    private String updDt;
    private String withdrawDt;

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getAddrDetail() { return addrDetail; }
    public void setAddrDetail(String addrDetail) { this.addrDetail = addrDetail; }
    public String getRefundBank() { return refundBank; }
    public void setRefundBank(String refundBank) { this.refundBank = refundBank; }
    public String getRefundAccount() { return refundAccount; }
    public void setRefundAccount(String refundAccount) { this.refundAccount = refundAccount; }
    public String getRefundHolder() { return refundHolder; }
    public void setRefundHolder(String refundHolder) { this.refundHolder = refundHolder; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRegDt() { return regDt; }
    public void setRegDt(String regDt) { this.regDt = regDt; }
    public String getUpdDt() { return updDt; }
    public void setUpdDt(String updDt) { this.updDt = updDt; }
    public String getWithdrawDt() { return withdrawDt; }
    public void setWithdrawDt(String withdrawDt) { this.withdrawDt = withdrawDt; }
    
}