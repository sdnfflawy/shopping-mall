package com.company.shop.mapper;

import com.company.shop.domain.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ProductMapper {

    Product selectById(@Param("id") Long id);
    List<Product> selectPublic(@Param("orderBy") String orderBy, @Param("offset") int offset, @Param("size") int size);
    long countPublic();
    List<Product> selectOn(@Param("limit") int limit, @Param("imageOnly") boolean imageOnly);
    List<Product> selectByIds(@Param("ids") List<Long> ids);

    int insert(Product p);
    int updateCode(@Param("id") Long id, @Param("code") String code);
    int update(Product p);
    int updateStatus(@Param("ids") List<Long> ids, @Param("status") String status);
    int softDelete(@Param("ids") List<Long> ids);

    List<Product> selectAdminList(@Param("from") String from, @Param("to") String to, @Param("qtype") String qtype,
                                  @Param("q") String q, @Param("status") String status,
                                  @Param("offset") int offset, @Param("size") int size);
    long countAdminList(@Param("from") String from, @Param("to") String to, @Param("qtype") String qtype,
                        @Param("q") String q, @Param("status") String status);
    List<Map<String, Object>> countByStatus();
    long countAll();

}