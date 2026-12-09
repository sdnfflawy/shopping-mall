package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.common.PageResult;
import com.company.shop.common.SessionUser;
import com.company.shop.common.Valid;
import com.company.shop.domain.Member;
import com.company.shop.mapper.MemberMapper;
import com.company.shop.mapper.OrderMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MemberService {
    public static final String ACTIVE = "ACTIVE";        // 정상
    public static final String WITHDRAWN = "WITHDRAWN";  // 고객 본인이 탈퇴
    public static final String DELETED = "DELETED";      // 관리자가 삭제 (화면 어디에도 보이지 않고 테이블에만 남음)

    private final MemberMapper mapper;
    private final OrderMapper orderMapper;
    private final PasswordEncoder encoder;

    public MemberService(MemberMapper mapper, OrderMapper orderMapper, PasswordEncoder encoder) {
        this.mapper = mapper;
        this.orderMapper = orderMapper;
        this.encoder = encoder;
    }

    /** 아이디 사용 가능 여부. 탈퇴한 회원의 아이디도 다시 쓸 수 없습니다(다른 시스템과 아이디로 연결되기 때문). */
    public boolean isAvailable(String memberId) {
        return mapper.selectById(Valid.memberId(memberId)) == null;
    }

    /** 휴대전화 사용 가능 여부 (명의 1명당 번호 1개). 탈퇴/삭제된 회원의 번호는 다시 쓸 수 있습니다. */
    public boolean isPhoneAvailable(String phone) {
        return mapper.countActiveByPhone(Valid.phone(phone), null) == 0;
    }

    @Transactional
    public Map<String, Object> join(Member in) {
        String id = Valid.memberId(in.getMemberId());
        if (mapper.selectById(id) != null) {
            throw new BizException("이미 사용 중인 아이디입니다.");
        }
        String phone = Valid.phone(in.getPhone());
        if (mapper.countActiveByPhone(phone, null) > 0) {
            throw new BizException("이미 가입된 전화번호입니다.");
        }
        Member m = new Member();
        m.setMemberId(id);
        m.setPassword(encoder.encode(Valid.password(in.getPassword())));
        m.setName(Valid.required(in.getName(), "이름", 50));
        m.setCarrier(Valid.carrier(in.getCarrier()));
        m.setPhone(phone);
        m.setEmail(Valid.emailOptional(in.getEmail()));      // 이메일은 선택 입력
        m.setZip(Valid.required(in.getZip(), "우편번호", 10));
        m.setAddr(Valid.required(in.getAddr(), "주소", 200));
        m.setAddrDetail(Valid.required(in.getAddrDetail(), "상세주소", 200));   // 상세주소가 없으면 배송 불가 → 필수
        m.setRole("USER");          // 화면에서 role/status 를 보내도 무시하고 서버가 정합니다
        m.setStatus("ACTIVE");
        mapper.insert(m);
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("memberId", m.getMemberId());
        r.put("name", m.getName());
        r.put("phone", m.getPhone());       // 가입완료 화면: 이메일 대신 전화번호 표시
        return r;
    }

    /**
     * 아이디 찾기: 가입 때 입력한 이름 + 휴대전화로 아이디를 찾습니다.
     * 아이디는 앞 4글자만 보여주고 나머지는 * 로 가립니다. (예: shopuser01 → shop******)
     */
    public List<Map<String, Object>> findId(String name, String phone) {
        String n = Valid.required(name, "이름", 50);
        String p = Valid.phone(phone);
        List<Member> found = mapper.selectActiveByNameAndPhone(n, p);
        if (found.isEmpty()) {
            throw new BizException("입력하신 정보와 일치하는 회원이 없습니다.");
        }
        List<Map<String, Object>> r = new ArrayList<Map<String, Object>>();
        for (Member m : found) {
            Map<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("memberId", maskId(m.getMemberId()));
            row.put("regDt", m.getRegDt() == null ? null : m.getRegDt().substring(0, 10));   // 가입일 (yyyy-MM-dd)
            r.add(row);
        }
        return r;
    }

    /** 앞 4글자만 남기고 나머지는 * 로 가림 */
    private static String maskId(String id) {
        if (id == null || id.length() <= 4) {
            return id;
        }
        StringBuilder sb = new StringBuilder(id.substring(0, 4));
        for (int i = 4; i < id.length(); i++) {
            sb.append('*');
        }
        return sb.toString();
    }

    public SessionUser login(String memberId, String password) {
        Member m = memberId == null ? null : mapper.selectById(memberId.trim());
        if (m == null || !"ACTIVE".equals(m.getStatus()) || password == null
                || !encoder.matches(password, m.getPassword())) {
            throw new BizException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        return new SessionUser(m.getMemberId(), m.getName(), m.getRole());
    }

    public Member profile(String memberId) {
        Member m = mapper.selectById(memberId);
        if (m == null || !"ACTIVE".equals(m.getStatus())) {
            throw new BizException(401, "로그인이 필요합니다.");
        }
        return m;
    }

    /** 내정보수정: 아이디/이름은 변경 불가. 비밀번호는 새 비밀번호를 입력한 경우에만 변경(비어 있으면 기존 비밀번호 유지) */
    @Transactional
    public void updateProfile(String memberId, Member in) {
        Member m = profile(memberId);   // m.password 에는 DB의 기존(암호화된) 비밀번호가 들어 있음
        if (in.getPassword() != null && !in.getPassword().isEmpty()) {
            m.setPassword(encoder.encode(Valid.password(in.getPassword())));
        }
        m.setCarrier(Valid.carrier(in.getCarrier()));
        String phone = Valid.phone(in.getPhone());
        if (mapper.countActiveByPhone(phone, memberId) > 0) {   // 본인 번호는 제외하고 다른 회원과 겹치는지 검사
            throw new BizException("이미 가입된 전화번호입니다.");
        }
        m.setPhone(phone);
        m.setEmail(Valid.emailOptional(in.getEmail()));      // 이메일은 선택 입력
        m.setZip(Valid.required(in.getZip(), "우편번호", 10));
        m.setAddr(Valid.required(in.getAddr(), "주소", 200));
        m.setAddrDetail(Valid.optional(in.getAddrDetail(), "상세주소", 200));
        // 환불계좌: 선택 입력이지만, 은행/계좌번호/예금주는 셋 다 입력하거나 셋 다 비워야 함
        String bank = Valid.refundBank(in.getRefundBank());
        String account = Valid.refundAccount(in.getRefundAccount());
        String holder = Valid.optional(in.getRefundHolder(), "예금주", 50);
        if (bank != null || account != null || holder != null) {
            if (bank == null) throw new BizException("환불계좌 은행을 선택하세요.");
            if (account == null) throw new BizException("환불계좌 번호를 입력하세요.");
            if (holder == null) throw new BizException("환불계좌 예금주를 입력하세요.");
        }
        m.setRefundBank(bank);
        m.setRefundAccount(account);
        m.setRefundHolder(holder);
        mapper.updateProfile(m);
    }

    @Transactional
    public void withdraw(String memberId, String password) {
        Member m = profile(memberId);
        if ("ADMIN".equals(m.getRole())) {
            throw new BizException("관리자 계정은 탈퇴할 수 없습니다.");
        }
        if (password == null || !encoder.matches(password, m.getPassword())) {
            throw new BizException("비밀번호가 올바르지 않습니다.");
        }
        checkNoOpenOrders(memberId, "진행 중인 주문(입금전/배송준비중/배송중/취소처리중/반품처리중)이 있어 탈퇴할 수 없습니다.\n"
                + "주문이 모두 끝난 뒤 탈퇴해주세요.");
        mapper.withdraw(memberId);
    }

    // ---- 관리자: 고객 조회 ----
    /** 한 페이지에 보여줄 수 있는 고객 수 (화면의 'N개씩 보기' 드롭다운과 같은 값). 기본 10개 */
    private static final List<Integer> ADMIN_PAGE_SIZES = Arrays.asList(10, 20, 30, 50);

    /**
     * 관리자 고객 목록.
     * from/to: 등록일(가입일) 범위 yyyy-MM-dd (to 날짜 하루 전체 포함)
     * qtype: id(아이디) / name(이름) / phone(휴대전화)
     *   - phone 은 하이픈 유무와 상관없이 숫자만 비교합니다. 01012341234, 010-1234-1234 모두 같은 고객을 찾습니다.
     */
    public PageResult<Member> adminList(String from, String to, String qtype, String q, Integer page, Integer size) {
        int p = Valid.page(page);
        int s = size != null && ADMIN_PAGE_SIZES.contains(size) ? size : 10;
        String kw = keyword(qtype, q);
        String f = date(from);
        String t = date(to);
        List<Member> list = mapper.selectList(f, t, qtype, kw, (p - 1) * s, s);
        return PageResult.of(list, mapper.countList(f, t, qtype, kw), p, s);
    }

    /** 엑셀 다운로드 한 번에 담는 최대 행 수 */
    private static final int EXCEL_MAX_ROWS = 100000;

    /** 관리자 엑셀 다운로드용: 검색 조건은 목록과 같고, 페이지 구분 없이 전부(최대 EXCEL_MAX_ROWS) 돌려줍니다 */
    public List<Member> adminExcelList(String from, String to, String qtype, String q) {
        return mapper.selectList(date(from), date(to), qtype, keyword(qtype, q), 0, EXCEL_MAX_ROWS);
    }

    /** 검색어 정리. 휴대전화 검색은 숫자만 남깁니다 */
    private String keyword(String qtype, String q) {
        String kw = q == null ? null : q.trim();
        if ("phone".equals(qtype) && kw != null && !kw.isEmpty()) {
            String digits = kw.replaceAll("[^0-9]", "");
            kw = digits.isEmpty() ? kw : digits;   // 숫자가 하나도 없으면 그대로 두어 아무 고객도 맞지 않게 함
        }
        return kw;
    }

    /** yyyy-MM-dd 형식만 받고, 그 외 값은 조건에서 뺍니다 */
    private String date(String v) {
        return v != null && v.matches("^\\d{4}-\\d{2}-\\d{2}$") ? v : null;
    }

    public Member adminGet(String memberId) {
        Member m = mapper.selectById(memberId);
        if (m == null || "ADMIN".equals(m.getRole()) || DELETED.equals(m.getStatus())) {
            throw new BizException("고객 정보를 찾을 수 없습니다.");
        }
        return m;
    }

    /** 관리자 고객 삭제: status 를 DELETED 로 변경. 주문 이력 보존을 위해 데이터는 지우지 않고, 관리자 화면에서도 숨김 */
    @Transactional
    public void adminDelete(String memberId) {
        adminGet(memberId);
        checkNoOpenOrders(memberId, "진행 중인 주문이 있는 고객은 삭제할 수 없습니다. 주문 처리를 먼저 끝내주세요.");
        mapper.adminDelete(memberId);
    }

    /** 처리가 끝나지 않은 주문(환불/배송이 남은 주문)이 있으면 탈퇴/삭제를 막습니다 */
    private void checkNoOpenOrders(String memberId, String message) {
        if (orderMapper.countOpenOrders(memberId) > 0) {
            throw new BizException(message);
        }
    }

}
