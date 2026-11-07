package com.work.mapper;

import com.work.domain.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MemberMapper {
    /** 회원을 등록하고 생성된 PK를 member.id에 설정한다. */
    int insert(Member member);
    /** 로그인 아이디 중복 개수를 반환한다. */
    int countByLoginId(@Param("loginId") String loginId);
    /** 본인을 제외한 이메일 중복 개수를 반환한다. */
    int countByEmail(@Param("email") String email, @Param("excludeMemberId") Long excludeMemberId);
    /** 로그인 인증에 필요한 비밀번호 해시를 포함해 회원을 조회한다. */
    Member findByLoginId(@Param("loginId") String loginId);
    /** 마이페이지용 회원 정보를 기본키로 조회한다. */
    Member findById(@Param("memberId") Long memberId);
    /** 본인 이름과 이메일을 수정한다. */
    int updateProfile(@Param("memberId") Long memberId, @Param("name") String name, @Param("email") String email);
    /** 본인 비밀번호 해시를 교체한다. */
    int updatePassword(@Param("memberId") Long memberId, @Param("passwordHash") String passwordHash);
}
