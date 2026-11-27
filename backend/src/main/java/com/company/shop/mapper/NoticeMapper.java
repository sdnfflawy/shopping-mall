package com.company.shop.mapper;

import com.company.shop.domain.Notice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeMapper {

    List<Notice> selectList(@Param("offset") int offset, @Param("size") int size);
    long count();
    Notice selectById(@Param("id") Long id);
    int insert(Notice n);
    int update(Notice n);
    int clearFeatured();
    int setFeatured(@Param("id") Long id, @Param("yn") String yn);
    int deleteByIds(@Param("ids") List<Long> ids);

}