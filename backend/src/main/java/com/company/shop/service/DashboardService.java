package com.company.shop.service;

import com.company.shop.domain.Notice;
import com.company.shop.mapper.InquiryMapper;
import com.company.shop.mapper.MemberMapper;
import com.company.shop.mapper.NoticeMapper;
import com.company.shop.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final OrderService orderService;
    private final MemberMapper memberMapper;
    private final ProductMapper productMapper;
    private final NoticeMapper noticeMapper;
    private final InquiryMapper inquiryMapper;

    public DashboardService(OrderService orderService, MemberMapper memberMapper, ProductMapper productMapper,
                            NoticeMapper noticeMapper, InquiryMapper inquiryMapper) {
        this.orderService = orderService;
        this.memberMapper = memberMapper;
        this.productMapper = productMapper;
        this.noticeMapper = noticeMapper;
        this.inquiryMapper = inquiryMapper;
    }

    public Map<String, Object> summary() {
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("orders", orderService.counts(null, false));

        long active = 0, withdrawn = 0;
        for (Map<String, Object> row : memberMapper.countByStatus()) {
            long cnt = ((Number) row.get("cnt")).longValue();
            if ("ACTIVE".equals(row.get("status"))) active = cnt;
            else withdrawn = cnt;
        }
        Map<String, Object> members = new LinkedHashMap<String, Object>();
        members.put("active", active);
        members.put("withdrawn", withdrawn);
        r.put("members", members);

        Map<String, Long> products = new LinkedHashMap<String, Long>();
        products.put(ProductService.ON, 0L);
        products.put(ProductService.SOLDOUT, 0L);
        products.put(ProductService.HIDDEN, 0L);
        for (Map<String, Object> row : productMapper.countByStatus()) {
            products.put((String) row.get("status"), ((Number) row.get("cnt")).longValue());
        }
        r.put("products", products);

        List<Notice> notices = noticeMapper.selectList(0, 4);
        r.put("notices", notices);
        r.put("unansweredInquiries", inquiryMapper.countUnanswered());
        return r;
    }

}