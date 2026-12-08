package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.common.PageResult;
import com.company.shop.common.Valid;
import com.company.shop.domain.Product;
import com.company.shop.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {
    public static final String ON = "ON";            // 판매함
    public static final String SOLDOUT = "SOLDOUT";  // 판매안함(품절로 표시, 구매 불가)
    public static final String HIDDEN = "HIDDEN";    // 진열안함(쇼핑몰에 보이지 않음)
    public static final String DELETED = "DELETED";  // 삭제(쇼핑몰·관리자 화면 어디에도 보이지 않고 테이블에만 남음)
    private static final List<String> STATUSES = Arrays.asList(ON, SOLDOUT, HIDDEN);

    private final ProductMapper mapper;

    public ProductService(ProductMapper mapper) {
        this.mapper = mapper;
    }

    // ---- 쇼핑몰(공개) ----
    public PageResult<Product> list(String sort, Integer page, Integer size) {
        String orderBy;
        if ("name".equals(sort)) {
            orderBy = "name ASC, product_id DESC";
        } else if ("priceAsc".equals(sort)) {
            orderBy = "price ASC, name ASC";
        } else if ("priceDesc".equals(sort)) {
            orderBy = "price DESC, name ASC";
        } else {
            orderBy = "product_id DESC";
        }
        int p = Valid.page(page);
        int s = Valid.size(size, 12, 48);
        return PageResult.of(mapper.selectPublic(orderBy, (p - 1) * s, s), mapper.countPublic(), p, s);
    }

    public Product get(Long id) {
        Product p = id == null ? null : mapper.selectById(id);
        if (p == null || HIDDEN.equals(p.getStatus()) || DELETED.equals(p.getStatus())) {
            throw new BizException("존재하지 않거나 판매하지 않는 상품입니다.");
        }
        return p;
    }

    /** 메인 화면: 대표 상품(가장 최근 등록한 판매중 상품), 최근 상품. (배너는 BannerService 가 따로 제공) */
    public Map<String, Object> main() {
        List<Product> recent = mapper.selectOn(4, false);
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("featured", recent.isEmpty() ? null : recent.get(0));
        r.put("recent", recent);
        return r;
    }

    // ---- 관리자 ----
    /** 엑셀 다운로드 한 번에 담는 최대 행 수 */
    private static final int EXCEL_MAX_ROWS = 100000;

    /** 관리자 엑셀 다운로드용: 검색 조건은 목록과 같고, 페이지 구분 없이 전부(최대 EXCEL_MAX_ROWS) 돌려줍니다 */
    public List<Product> adminExcelList(String from, String to, String qtype, String q, String status) {
        String st = STATUSES.contains(status) ? status : null;
        String kw = q == null ? null : q.trim();
        return mapper.selectAdminList(from, to, qtype, kw, st, 0, EXCEL_MAX_ROWS);
    }

    public Map<String, Object> adminList(String from, String to, String qtype, String q, String status,
                                         Integer page, Integer size) {
        int p = Valid.page(page);
        int s = Valid.size(size, 20, 100);
        String st = STATUSES.contains(status) ? status : null;
        String kw = q == null ? null : q.trim();
        List<Product> list = mapper.selectAdminList(from, to, qtype, kw, st, (p - 1) * s, s);
        long total = mapper.countAdminList(from, to, qtype, kw, st);

        long on = 0, soldout = 0, hidden = 0;
        for (Map<String, Object> row : mapper.countByStatus()) {
            long cnt = ((Number) row.get("cnt")).longValue();
            if (ON.equals(row.get("status"))) on = cnt;
            else if (SOLDOUT.equals(row.get("status"))) soldout = cnt;
            else if (HIDDEN.equals(row.get("status"))) hidden = cnt;
        }
        Map<String, Object> counts = new LinkedHashMap<String, Object>();
        counts.put("total", on + soldout + hidden);
        counts.put("on", on);
        counts.put("soldout", soldout);
        counts.put("hidden", hidden);

        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("counts", counts);
        r.put("page", PageResult.of(list, total, p, s));
        return r;
    }

    public Product adminGet(Long id) {
        Product p = id == null ? null : mapper.selectById(id);
        if (p == null || DELETED.equals(p.getStatus())) {
            throw new BizException("상품을 찾을 수 없습니다.");
        }
        return p;
    }

    private Product clean(Product in) {
        Product p = new Product();
        p.setName(Valid.required(in.getName(), "상품명", 200));
        long price = in.getPrice() == null ? -1 : in.getPrice();
        if (price < 0 || price > 2000000000L) {
            throw new BizException("판매가를 올바르게 입력하세요.");
        }
        p.setPrice(price);
        Long cpIn = in.getConsumerPrice();
        if(cpIn != null && (cpIn < 0 || cpIn > 2000000000L)) {
        	throw new BizException("소비자가를 올바르게 입력하세요.");
        }
        long cp = cpIn == null || cpIn == 0 ? price : cpIn;
        p.setConsumerPrice(cp);
        if (!STATUSES.contains(in.getStatus())) {
            throw new BizException("상품 상태를 선택하세요.");
        }
        p.setStatus(in.getStatus());
        p.setImagePath(Valid.imagePath(in.getImagePath()));
        String d = in.getDescription();
        if (d != null && d.length() > 500000) {
            throw new BizException("상세설명이 너무 깁니다.");
        }
        p.setDescription(d);
        return p;
    }

    /** 상품코드: M + 7자리 (M000000A, M000000B ...). 등록 직후 번호(id)로 자동 부여 */
    static String codeOf(long id) {
        String s = Long.toString(id + 9, 36).toUpperCase();
        StringBuilder sb = new StringBuilder("M");
        for (int i = s.length(); i < 7; i++) {
            sb.append('0');
        }
        return sb.append(s).toString();
    }

    @Transactional
    public Product create(Product in) {
        Product p = clean(in);
        mapper.insert(p);
        mapper.updateCode(p.getProductId(), codeOf(p.getProductId()));
        return mapper.selectById(p.getProductId());
    }

    @Transactional
    public void update(Long id, Product in) {
        adminGet(id);
        Product p = clean(in);
        p.setProductId(id);
        mapper.update(p);
    }

    @Transactional
    public void setStatus(List<Long> ids, String status) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException("상품을 선택하세요.");
        }
        if (!STATUSES.contains(status)) {
            throw new BizException("상품 상태가 올바르지 않습니다.");
        }
        mapper.updateStatus(ids, status);
    }

    @Transactional
    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException("상품을 선택하세요.");
        }
        mapper.softDelete(ids);   // DELETE 하지 않고 status = DELETED 로 변경
    }
}