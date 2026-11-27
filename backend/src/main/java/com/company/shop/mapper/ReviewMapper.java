package com.company.shop.mapper;

import com.company.shop.domain.Review;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ReviewMapper {

    Map<String, Object> selectItemForReview(@Param("itemId") Long itemId);
    int insert(Review r);
    Review selectById(@Param("id") Long id);
    List<Review> selectByProduct(@Param("productId") Long productId, @Param("limit") int limit);
    List<Review> selectBoard(@Param("offset") int offset, @Param("size") int size);
    long countBoard();

}