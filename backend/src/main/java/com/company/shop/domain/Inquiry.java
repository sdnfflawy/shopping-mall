package com.company.shop.domain;

public class Inquiry {

    private Long inquiryId;
    private Long seqNo;
    private String memberId;
    private String title;
    private String content;
    private String answer;
    private String answerDt;
    private String answeredYn;
    private String regDt;
    private Boolean mine;

    public Long getInquiryId() { return inquiryId; }
    public void setInquiryId(Long inquiryId) { this.inquiryId = inquiryId; }
    public Long getSeqNo() { return seqNo; }
    public void setSeqNo(Long seqNo) { this.seqNo = seqNo; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getAnswerDt() { return answerDt; }
    public void setAnswerDt(String answerDt) { this.answerDt = answerDt; }
    public String getAnsweredYn() { return answeredYn; }
    public void setAnsweredYn(String answeredYn) { this.answeredYn = answeredYn; }
    public String getRegDt() { return regDt; }
    public void setRegDt(String regDt) { this.regDt = regDt; }
    public Boolean getMine() { return mine; }
    public void setMine(Boolean mine) { this.mine = mine; }
    
}