package com.company.shop.common;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/** 입력값 검증/변환 도우미 (서버에서 반드시 다시 검사합니다. 화면 검사만 믿으면 안 됩니다) */
public final class Valid {
    
    private static final Pattern ID = Pattern.compile("^[a-z0-9]{4,20}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** 환불계좌 은행 목록 (화면 드롭다운: frontend/src/utils/format.js 의 REFUND_BANKS 와 같은 순서·이름) */
    public static final List<String> REFUND_BANKS = Collections.unmodifiableList(Arrays.asList(
            "국민은행", "신한은행", "우리은행", "하나은행", "기업은행", "농협은행", "SC제일은행", "한국씨티은행",
            "카카오뱅크", "케이뱅크", "토스뱅크", "iM뱅크", "부산은행", "경남은행", "광주은행", "전북은행",
            "제주은행", "수협은행", "새마을금고", "신협", "우체국"));

    private Valid() { }

    public static String memberId(String v) {
        String s = v == null ? "" : v.trim();
        if (!ID.matcher(s).matches()) {
            throw new BizException("아이디는 영문 소문자와 숫자 4~20자로 입력하세요.");
        }
        return s;
    }

    public static String password(String v) {
        String s = v == null ? "" : v;
        if (s.length() < 8 || s.length() > 20 || !s.matches(".*[A-Za-z].*") || !s.matches(".*[0-9].*")) {
            throw new BizException("비밀번호는 영문과 숫자를 포함해 8~20자로 입력하세요.");
        }
        return s;
    }

    public static String required(String v, String label, int max) {
        String s = v == null ? "" : v.trim();
        if (s.isEmpty()) {
            throw new BizException(label + "을(를) 입력하세요.");
        }
        if (s.length() > max) {
            throw new BizException(label + "은(는) " + max + "자 이내로 입력하세요.");
        }
        return s;
    }

    public static String optional(String v, String label, int max) {
        String s = v == null ? "" : v.trim();
        if (s.length() > max) {
            throw new BizException(label + "은(는) " + max + "자 이내로 입력하세요.");
        }
        return s.isEmpty() ? null : s;
    }

    /** 휴대전화: 숫자만 추출해 010-1234-5678 형식으로 저장 */
    public static String phone(String v) {
        String d = v == null ? "" : v.replaceAll("[^0-9]", "");
        if (!d.matches("^01[0-9][0-9]{7,8}$")) {
            throw new BizException("휴대전화 번호 형식이 올바르지 않습니다.");
        }
        return d.length() == 11
                ? d.substring(0, 3) + "-" + d.substring(3, 7) + "-" + d.substring(7)
                : d.substring(0, 3) + "-" + d.substring(3, 6) + "-" + d.substring(6);
    }

    public static String email(String v) {
        String s = required(v, "이메일", 100);
        if (!EMAIL.matcher(s).matches()) {
            throw new BizException("이메일 형식이 올바르지 않습니다.");
        }
        return s;
    }

    /** 이메일(선택 입력): 비어 있으면 null, 입력했다면 형식 검사 */
    public static String emailOptional(String v) {
        String s = v == null ? "" : v.trim();
        return s.isEmpty() ? null : email(s);
    }

    /** 환불계좌 은행(선택): 비어 있으면 null, 목록에 없는 은행이면 오류 */
    public static String refundBank(String v) {
        String s = v == null ? "" : v.trim();
        if (s.isEmpty()) {
            return null;
        }
        if (!REFUND_BANKS.contains(s)) {
            throw new BizException("환불계좌 은행을 목록에서 선택하세요.");
        }
        return s;
    }

    /** 환불계좌 번호(선택): 숫자와 하이픈(-)만, 숫자 8~20자리. 공백은 제거해서 저장 */
    public static String refundAccount(String v) {
        String s = v == null ? "" : v.replaceAll("\\s", "");
        if (s.isEmpty()) {
            return null;
        }
        String digits = s.replace("-", "");
        if (!s.matches("^[0-9-]+$") || digits.length() < 8 || digits.length() > 20 || s.length() > 30) {
            throw new BizException("환불계좌 번호는 숫자(하이픈 가능) 8~20자리로 입력하세요.");
        }
        return s;
    }

    public static String carrier(String v) {
        if (v == null || !v.matches("^0[1-6]$")) {
            throw new BizException("통신사를 선택하세요.");
        }
        return v;
    }

    /** 공개 목록용 아이디 마스킹: kim4123 -> kim4*** */
    public static String mask(String id) {
        if (id == null || id.isEmpty()) {
            return "";
        }
        int show = Math.min(4, Math.max(1, id.length() - 1));
        return id.substring(0, show) + "***";
    }

    public static int page(Integer p) {
        return p == null || p < 1 ? 1 : p;
    }

    public static int size(Integer s, int def, int max) {
        return s == null || s < 1 ? def : Math.min(s, max);
    }

    /** 업로드된 이미지 경로만 허용 (/uploads/... ). 임의 외부 주소/경로 조작 방지 */
    public static String imagePath(String v) {
        String s = v == null ? "" : v.trim();
        if (s.isEmpty()) {
            return null;
        }
        if (!s.startsWith("/uploads/") || s.contains("..") || s.length() > 300) {
            throw new BizException("이미지 경로가 올바르지 않습니다.");
        }
        return s;
    }

}