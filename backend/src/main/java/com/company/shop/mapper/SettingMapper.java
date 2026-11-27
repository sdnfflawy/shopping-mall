package com.company.shop.mapper;

import org.apache.ibatis.annotations.Param;

public interface SettingMapper {
    String get(@Param("key") String key);
    int put(@Param("key") String key, @Param("value") String value);
}
