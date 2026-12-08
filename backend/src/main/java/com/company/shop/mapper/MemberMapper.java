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
    List<Member> selectList(@Param("from") String from, @Param("to") String to,
                            @Param("qtype") String qtype, @Param("q") String q,
                            @Param("offset") int offset, @Param("size") int size);
    long countList(@Param("from") String from, @Param("to") String to,
                   @Param("qtype") String qtype, @Param("q") String q);
    List<Map<String, Object>> countByStatus();

    /** 같은 휴대전화로 가입된 정상(ACTIVE) 회원 수. excludeMemberId 가 있으면 그 회원(본인)은 빼고 셉니다 */
    int countActiveByPhone(@Param("phone") String phone, @Param("excludeMemberId") String excludeMemberId);
    /** 아이디 찾기: 이름 + 휴대전화가 모두 일치하는 정상(ACTIVE) 일반회원 */
    List<Member> selectActiveByNameAndPhone(@Param("name") String name, @Param("phone") String phone);
    
}
