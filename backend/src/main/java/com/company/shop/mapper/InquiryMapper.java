package com.company.shop.mapper;

import com.company.shop.domain.Inquiry;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface InquiryMapper {
    
    List<Inquiry> selectList(@Param("offset") int offset, @Param("size") int size);
    long count();
    long countUnanswered();
    Inquiry selectById(@Param("id") Long id);
    int insert(Inquiry q);
    int update(Inquiry q);
    int answer(@Param("id") Long id, @Param("answer") String answer);

}