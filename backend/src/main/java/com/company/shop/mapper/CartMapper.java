package com.company.shop.mapper;

import com.company.shop.domain.CartItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CartMapper {

    List<CartItem> selectByMember(@Param("memberId") String memberId);
    int upsert(@Param("memberId") String memberId, @Param("productId") Long productId, @Param("qty") int qty);
    int updateQty(@Param("memberId") String memberId, @Param("productId") Long productId, @Param("qty") int qty);
    int delete(@Param("memberId") String memberId, @Param("productId") Long productId);
    int deleteMany(@Param("memberId") String memberId, @Param("productIds") List<Long> productIds);
    
}