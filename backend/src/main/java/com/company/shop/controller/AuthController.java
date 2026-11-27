package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.SessionUser;
import com.company.shop.common.Sessions;
import com.company.shop.domain.LoginRequest;
import com.company.shop.domain.Member;
import com.company.shop.domain.PasswordRequest;
import com.company.shop.service.MemberService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    
    private final MemberService memberService;

    public AuthController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/auth/login")
    public ApiResponse<SessionUser> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        SessionUser u = memberService.login(req.getMemberId(), req.getPassword());
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();                       // 세션 고정 공격 방지: 로그인 때 새 세션 발급
        }
        request.getSession(true).setAttribute(Sessions.KEY, u);
        return ApiResponse.ok(u);
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        if (s != null) {
            s.invalidate();
        }
        return ApiResponse.done("로그아웃되었습니다.");
    }

    /** 현재 로그인 정보. 로그인 안 했으면 data 가 null */
    @GetMapping("/auth/me")
    public ApiResponse<SessionUser> me(HttpServletRequest request) {
        return ApiResponse.ok(Sessions.get(request.getSession(false)));
    }

    @PostMapping("/auth/join")
    public ApiResponse<Map<String, Object>> join(@RequestBody Member m) {
        return ApiResponse.ok(memberService.join(m));
    }

    @GetMapping("/auth/check-id")
    public ApiResponse<Boolean> checkId(@RequestParam String memberId) {
        return ApiResponse.ok(memberService.isAvailable(memberId));
    }

    /** 휴대전화 중복확인: true 면 사용 가능, false 면 이미 가입된 번호 */
    @GetMapping("/auth/check-phone")
    public ApiResponse<Boolean> checkPhone(@RequestParam String phone) {
        return ApiResponse.ok(memberService.isPhoneAvailable(phone));
    }

    /** 아이디 찾기: { name, phone } → [{ memberId: "shop******", regDt: "2026-11-27" }] */
    @PostMapping("/auth/find-id")
    public ApiResponse<List<Map<String, Object>>> findId(@RequestBody Member m) {
        return ApiResponse.ok(memberService.findId(m.getName(), m.getPhone()));
    }

    @GetMapping("/members/me")
    public ApiResponse<Member> myInfo(HttpSession session) {
        return ApiResponse.ok(memberService.profile(Sessions.require(session).getMemberId()));
    }

    @PutMapping("/members/me")
    public ApiResponse<Void> updateMyInfo(@RequestBody Member m, HttpSession session) {
        memberService.updateProfile(Sessions.require(session).getMemberId(), m);
        return ApiResponse.done("회원 정보가 수정되었습니다.");
    }

    @PostMapping("/members/me/withdraw")
    public ApiResponse<Void> withdraw(@RequestBody PasswordRequest req, HttpSession session) {
        memberService.withdraw(Sessions.require(session).getMemberId(), req.getPassword());
        session.invalidate();
        return ApiResponse.done("탈퇴되었습니다.");
    }

}