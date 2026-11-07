package com.work.mapper;

import com.work.domain.CategorySummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatisticsMapper {
    /** 로그인 회원의 선택 월 수입 합계를 반환한다. */
    BigDecimal sumIncome(@Param("memberId") Long memberId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    /** 로그인 회원의 선택 월 지출 합계를 반환한다. */
    BigDecimal sumExpense(@Param("memberId") Long memberId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    /** 로그인 회원의 선택 월 수입을 카테고리별로 집계한다. */
    List<CategorySummary> incomeByCategory(@Param("memberId") Long memberId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    /** 로그인 회원의 선택 월 지출을 카테고리별로 집계한다. */
    List<CategorySummary> expenseByCategory(@Param("memberId") Long memberId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
