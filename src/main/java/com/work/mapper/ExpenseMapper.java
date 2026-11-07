package com.work.mapper;

import com.work.domain.Expense;
import com.work.dto.TransactionSearchCriteria;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExpenseMapper {
    /** 세션 회원 ID가 포함된 지출을 저장하고 생성 PK를 설정한다. */
    int insert(Expense expense);
    /** 회원·기간·카테고리·내용 조건과 LIMIT/OFFSET으로 지출 목록을 반환한다. */
    List<Expense> search(@Param("memberId") Long memberId, @Param("criteria") TransactionSearchCriteria criteria);
    /** 같은 검색 조건의 전체 건수를 반환한다. */
    long count(@Param("memberId") Long memberId, @Param("criteria") TransactionSearchCriteria criteria);
    /** 지출 ID와 회원 ID가 모두 일치하는 한 건만 반환한다. */
    Expense findOwnedById(@Param("expenseId") Long expenseId, @Param("memberId") Long memberId);
    /** 지출 ID와 회원 ID가 일치하는 본인 지출만 수정한다. */
    int update(Expense expense);
    /** 지출 ID와 회원 ID가 일치하는 본인 지출만 삭제한다. */
    int delete(@Param("expenseId") Long expenseId, @Param("memberId") Long memberId);
    /** 대시보드에 표시할 로그인 회원의 최신 지출을 반환한다. */
    List<Expense> findRecent(@Param("memberId") Long memberId, @Param("limit") int limit);
}
