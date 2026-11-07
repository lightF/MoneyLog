package com.work.mapper;

import com.work.domain.Category;
import com.work.domain.TransactionType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryMapper {
    /** 회원가입 직후 기본 카테고리 여러 건을 한 번에 등록한다. */
    int insertDefaults(@Param("memberId") Long memberId,
                       @Param("type") TransactionType type,
                       @Param("names") List<String> names);
    /** 회원이 직접 만든 카테고리 한 건을 등록한다. */
    int insert(Category category);
    /** 회원과 유형에 속한 활성 카테고리를 조회한다. */
    List<Category> findByMemberAndType(@Param("memberId") Long memberId, @Param("type") TransactionType type);
    /** 카테고리가 로그인 회원 소유이며 요청 유형과 일치하는지 확인한다. */
    int countOwnedCategory(@Param("categoryId") Long categoryId,
                           @Param("memberId") Long memberId,
                           @Param("type") TransactionType type);
    /** 같은 이름의 카테고리 중복 개수를 반환한다. */
    int countDuplicateName(@Param("memberId") Long memberId,
                           @Param("type") TransactionType type,
                           @Param("name") String name);
    /** 수정 대상 외에 같은 유형·이름을 사용하는 활성 카테고리가 있는지 확인한다. */
    int countDuplicateNameExceptId(@Param("memberId") Long memberId,
                                   @Param("categoryId") Long categoryId,
                                   @Param("type") TransactionType type,
                                   @Param("name") String name);
    /** ID와 회원 ID를 함께 사용해 로그인 회원 소유의 카테고리 한 건을 조회한다. */
    Category findOwnedById(@Param("categoryId") Long categoryId, @Param("memberId") Long memberId);
    /** 로그인 회원 소유의 활성 카테고리 이름만 변경한다. */
    int updateName(@Param("categoryId") Long categoryId,
                   @Param("memberId") Long memberId,
                   @Param("name") String name);
    /** 수입·지출 내역에서 사용 중인 카테고리인지 확인한다. */
    int countUsage(@Param("categoryId") Long categoryId, @Param("memberId") Long memberId);
    /** 로그인 회원 소유의 카테고리만 비활성화한다. */
    int deactivate(@Param("categoryId") Long categoryId, @Param("memberId") Long memberId);
}
