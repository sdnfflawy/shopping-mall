package com.company.shop.config;

import com.company.shop.common.SessionUser;
import com.company.shop.common.Sessions;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 로그인/권한 검사.
 *  - /api/admin/**           : 관리자(ADMIN)만
 *  - 공개 API(상품/공지/후기 조회, 로그인, 가입 등) : 누구나
 *  - 그 외 /api/**           : 로그인한 회원만
 * 로그인 정보는 브라우저가 보내는 세션 쿠키(JSESSIONID)로 서버가 판단합니다. (화면에서 보내는 헤더를 믿지 않음)
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws IOException {
        if ("OPTIONS".equals(req.getMethod())) {
            return true;
        }
        String uri = req.getRequestURI();
        SessionUser u = Sessions.get(req.getSession(false));

        if (uri.startsWith("/api/admin/")) {
            if (u == null) {
                return deny(res, 401, "로그인이 필요합니다.");
            }
            if (!u.isAdmin()) {
                return deny(res, 403, "관리자만 사용할 수 있습니다.");
            }
            return true;
        }
        if (isPublic(req.getMethod(), uri)) {
            return true;
        }
        if (u == null) {
            return deny(res, 401, "로그인이 필요합니다.");
        }
        return true;
    }

    private boolean isPublic(String method, String uri) {
        if (uri.equals("/api/auth/login") || uri.equals("/api/auth/logout") || uri.equals("/api/auth/join")
                || uri.equals("/api/auth/check-id") || uri.equals("/api/auth/me")
                || uri.equals("/api/auth/check-phone") || uri.equals("/api/auth/find-id")
                || uri.equals("/api/main") || uri.equals("/api/config")) {
            return true;
        }
        if ("GET".equals(method)) {
            return uri.startsWith("/api/products") || uri.startsWith("/api/notices")
                    || uri.startsWith("/api/reviews") || uri.equals("/api/inquiries");
        }
        return false;
    }

    private boolean deny(HttpServletResponse res, int status, String msg) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"success\":false,\"message\":\"" + msg + "\"}");
        return false;
    }

}