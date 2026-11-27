package com.company.shop.common;

import javax.servlet.http.HttpSession;

public final class Sessions {
    
    public static final String KEY = "LOGIN_USER";

    private Sessions() { }

    public static SessionUser get(HttpSession session) {
        return session == null ? null : (SessionUser) session.getAttribute(KEY);
    }

    public static SessionUser require(HttpSession session) {
        SessionUser u = get(session);
        if (u == null) {
            throw new BizException(401, "로그인이 필요합니다.");
        }
        return u;
    }

}