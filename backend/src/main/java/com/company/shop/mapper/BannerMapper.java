package com.company.shop.mapper;

import com.company.shop.domain.Banner;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BannerMapper {
    List<Banner> selectActive();
    List<Banner> selectAll();
    Banner selectById(@Param("id") Long id);
    int count();
    int maxSort();
    int insert(Banner b);
    int update(Banner b);
    int delete(@Param("id") Long id);
    int updateSort(@Param("id") Long id, @Param("sortNo") int sortNo);
}