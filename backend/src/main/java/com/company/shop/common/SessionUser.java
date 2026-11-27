package com.company.shop.common;

import java.io.Serializable;

/** 로그인 후 서버 세션(HttpSession)에 저장되는 최소 정보. 응답(JSON)으로도 내려갑니다. */
public class SessionUser implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private String memberId;
    private String name;
    private String role;

    public SessionUser() { }

    public SessionUser(String memberId, String name, String role) {
        this.memberId = memberId;
        this.name = name;
        this.role = role;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }

}