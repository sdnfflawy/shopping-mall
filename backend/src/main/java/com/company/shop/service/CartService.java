package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.domain.CartItem;
import com.company.shop.domain.Product;
import com.company.shop.mapper.CartMapper;
import com.company.shop.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public CartService(CartMapper cartMapper, ProductMapper productMapper) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
    }

    public List<CartItem> list(String memberId) {
        return cartMapper.selectByMember(memberId);
    }

    public void add(String memberId, Long productId, Integer qty) {
        int q = checkQty(qty);
        Product p = productId == null ? null : productMapper.selectById(productId);
        if (p == null || !ProductService.ON.equals(p.getStatus())) {
            throw new BizException("현재 구매할 수 없는 상품입니다.");
        }
        cartMapper.upsert(memberId, productId, q);
    }

    public void setQty(String memberId, Long productId, Integer qty) {
        cartMapper.updateQty(memberId, productId, checkQty(qty));
    }

    public void remove(String memberId, Long productId) {
        cartMapper.delete(memberId, productId);
    }

    private int checkQty(Integer qty) {
        if (qty == null || qty < 1 || qty > 99) {
            throw new BizException("수량은 1~99개까지 선택할 수 있습니다.");
        }
        return qty;
    }

}