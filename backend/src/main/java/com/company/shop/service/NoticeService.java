package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.common.PageResult;
import com.company.shop.common.Valid;
import com.company.shop.domain.Notice;
import com.company.shop.mapper.NoticeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoticeService {

    private final NoticeMapper mapper;

    public NoticeService(NoticeMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<Notice> list(Integer page, Integer size) {
        int p = Valid.page(page);
        int s = Valid.size(size, 10, 100);
        return PageResult.of(mapper.selectList((p - 1) * s, s), mapper.count(), p, s);
    }

    public Notice get(Long id) {
        Notice n = id == null ? null : mapper.selectById(id);
        if (n == null) {
            throw new BizException("게시글을 찾을 수 없습니다.");
        }
        return n;
    }

    @Transactional
    public Notice create(Notice in) {
        Notice n = new Notice();
        n.setTitle(Valid.required(in.getTitle(), "제목", 200));
        n.setContent(Valid.required(in.getContent(), "내용", 100000));
        mapper.insert(n);
        return get(n.getNoticeId());
    }

    @Transactional
    public void update(Long id, Notice in) {
        get(id);
        Notice n = new Notice();
        n.setNoticeId(id);
        n.setTitle(Valid.required(in.getTitle(), "제목", 200));
        n.setContent(Valid.required(in.getContent(), "내용", 100000));
        mapper.update(n);
    }

    /** 대표 게시글은 1개만. 이미 대표면 해제, 아니면 기존 대표를 풀고 지정 */
    @Transactional
    public void toggleFeatured(Long id) {
        Notice n = get(id);
        if ("Y".equals(n.getFeaturedYn())) {
            mapper.setFeatured(id, "N");
        } else {
            mapper.clearFeatured();
            mapper.setFeatured(id, "Y");
        }
    }

    @Transactional
    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException("게시글을 선택하세요.");
        }
        mapper.deleteByIds(ids);
    }

}