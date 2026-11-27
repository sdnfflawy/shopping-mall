package com.company.shop.domain;

public class Notice {

    private Long noticeId;
    private Long seqNo;
    private String title;
    private String content;
    private String featuredYn;
    private String regDt;
    private String updDt;

    public Long getNoticeId() { return noticeId; }
    public void setNoticeId(Long noticeId) { this.noticeId = noticeId; }
    public Long getSeqNo() { return seqNo; }
    public void setSeqNo(Long seqNo) { this.seqNo = seqNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getFeaturedYn() { return featuredYn; }
    public void setFeaturedYn(String featuredYn) { this.featuredYn = featuredYn; }
    public String getRegDt() { return regDt; }
    public void setRegDt(String regDt) { this.regDt = regDt; }
    public String getUpdDt() { return updDt; }
    public void setUpdDt(String updDt) { this.updDt = updDt; }
    
}