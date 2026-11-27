package com.company.shop.mapper;

import com.company.shop.domain.Member;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface MemberMapper {

    Member selectById(@Param("memberId") String memberId);
    int insert(Member m);
    int updateProfile(Member m);
    int withdraw(@Param("memberId") String memberId);
    int adminDelete(@Param("memberId") String memberId);
    List<Member> selectList(@Param("qtype") String qtype, @Param("q") String q,
                            @Param("offset") int offset, @Param("size") int size);
    long countList(@Param("qtype") String qtype, @Param("q") String q);
    List<Map<String, Object>> countByStatus();
    
}