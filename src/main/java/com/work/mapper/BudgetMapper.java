package com.work.mapper;

import com.work.domain.MonthlyBudget;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

@Mapper
public interface BudgetMapper {
    /** 회원 ID와 대상 월이 일치하는 예산 한 건을 반환한다. */
    MonthlyBudget findByMonth(@Param("memberId") Long memberId, @Param("budgetMonth") LocalDate budgetMonth);
    /** 회원의 새 월 예산을 등록하고 생성 PK를 설정한다. */
    int insert(MonthlyBudget budget);
    /** 예산 ID와 회원 ID가 모두 일치하는 본인 예산만 수정한다. */
    int update(MonthlyBudget budget);
}
