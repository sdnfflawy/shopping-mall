package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.common.PageResult;
import com.company.shop.common.Valid;
import com.company.shop.domain.Review;
import com.company.shop.domain.ReviewRequest;
import com.company.shop.mapper.ReviewMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReviewService {

    private final ReviewMapper mapper;

    public ReviewService(ReviewMapper mapper) {
        this.mapper = mapper;
    }

    /** 후기 작성: 내 주문의 상품이고, 배송완료 상태이며, 아직 후기가 없어야 함. 내용 10자 이상 */
    public Review create(String memberId, ReviewRequest req) {
        String content = Valid.required(req.getContent(), "후기 내용", 2000);
        if (content.length() < 10) {
            throw new BizException("후기 내용은 10자 이상 입력해야 합니다.");
        }
        Map<String, Object> info = req.getOrderItemId() == null ? null : mapper.selectItemForReview(req.getOrderItemId());
        if (info == null || !memberId.equals(info.get("memberId"))) {
            throw new BizException("후기를 작성할 수 없는 주문입니다.");
        }
        if (!OrderService.DELIVERED.equals(info.get("orderStatus"))) {
            throw new BizException("배송완료된 주문만 후기를 작성할 수 있습니다.");
        }
        if ("RETURNED".equals(info.get("itemStatus")) || "RETURNING".equals(info.get("itemStatus"))) {
            throw new BizException("반품한 상품은 후기를 작성할 수 없습니다.");
        }
        Review r = new Review();
        r.setOrderItemId(req.getOrderItemId());
        r.setProductId(info.get("productId") == null ? null : ((Number) info.get("productId")).longValue());
        r.setMemberId(memberId);
        r.setContent(content);
        r.setImagePath(Valid.imagePath(req.getImagePath()));
        try {
            mapper.insert(r);
        } catch (DuplicateKeyException e) {
            throw new BizException("이미 후기를 작성한 상품입니다.");
        }
        return get(r.getReviewId());
    }

    public Review get(Long id) {
        Review r = id == null ? null : mapper.selectById(id);
        if (r == null) {
            throw new BizException("후기를 찾을 수 없습니다.");
        }
        r.setMemberId(Valid.mask(r.getMemberId()));
        return r;
    }

    public List<Review> byProduct(Long productId, Integer limit) {
        List<Review> list = mapper.selectByProduct(productId, Valid.size(limit, 5, 50));
        for (Review r : list) {
            r.setMemberId(Valid.mask(r.getMemberId()));
        }
        return list;
    }

    public PageResult<Review> board(Integer page, Integer size) {
        int p = Valid.page(page);
        int s = Valid.size(size, 10, 50);
        List<Review> list = mapper.selectBoard((p - 1) * s, s);
        for (Review r : list) {
            r.setMemberId(Valid.mask(r.getMemberId()));
        }
        return PageResult.of(list, mapper.countBoard(), p, s);
    }

}