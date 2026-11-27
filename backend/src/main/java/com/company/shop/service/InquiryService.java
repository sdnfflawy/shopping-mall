package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.common.PageResult;
import com.company.shop.common.SessionUser;
import com.company.shop.common.Valid;
import com.company.shop.domain.Inquiry;
import com.company.shop.mapper.InquiryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InquiryService {

    private final InquiryMapper mapper;

    public InquiryService(InquiryMapper mapper) {
        this.mapper = mapper;
    }

    /** 공개 목록: 작성자 아이디는 마스킹, 본인 글 여부(mine)만 알려줌 */
    public PageResult<Inquiry> list(SessionUser u, Integer page, Integer size) {
        int p = Valid.page(page);
        int s = Valid.size(size, 10, 100);
        List<Inquiry> list = mapper.selectList((p - 1) * s, s);
        for (Inquiry q : list) {
            q.setMine(u != null && u.getMemberId().equals(q.getMemberId()));
            q.setMemberId(Valid.mask(q.getMemberId()));
        }
        return PageResult.of(list, mapper.count(), p, s);
    }

    /** 본인(또는 관리자)만 상세 조회 */
    public Inquiry get(SessionUser u, Long id) {
        Inquiry q = id == null ? null : mapper.selectById(id);
        if (q == null) {
            throw new BizException("문의를 찾을 수 없습니다.");
        }
        if (!u.isAdmin() && !u.getMemberId().equals(q.getMemberId())) {
            throw new BizException(403, "본인이 작성한 문의만 조회할 수 있습니다.");
        }
        q.setMine(u.getMemberId().equals(q.getMemberId()));
        return q;
    }

    public Inquiry create(String memberId, Inquiry in) {
        Inquiry q = new Inquiry();
        q.setMemberId(memberId);
        q.setTitle(Valid.required(in.getTitle(), "제목", 200));
        q.setContent(Valid.required(in.getContent(), "내용", 5000));
        mapper.insert(q);
        return q;
    }

    public void update(SessionUser u, Long id, Inquiry in) {
        Inquiry q = get(u, id);
        if (!u.getMemberId().equals(q.getMemberId())) {
            throw new BizException(403, "본인이 작성한 문의만 수정할 수 있습니다.");
        }
        q.setTitle(Valid.required(in.getTitle(), "제목", 200));
        q.setContent(Valid.required(in.getContent(), "내용", 5000));
        mapper.update(q);
    }

    // ---- 관리자 ----
    public PageResult<Inquiry> adminList(Integer page, Integer size) {
        int p = Valid.page(page);
        int s = Valid.size(size, 20, 100);
        return PageResult.of(mapper.selectList((p - 1) * s, s), mapper.count(), p, s);
    }

    public void answer(Long id, String answer) {
        if (id == null || mapper.selectById(id) == null) {
            throw new BizException("문의를 찾을 수 없습니다.");
        }
        mapper.answer(id, Valid.required(answer, "답변", 5000));
    }

}