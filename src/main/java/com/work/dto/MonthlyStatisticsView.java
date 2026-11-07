package com.work.dto;

import com.work.domain.CategorySummary;
import com.work.domain.MonthlyBudget;
import com.work.domain.MonthlySummary;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

/** 통계·대시보드 화면에 전달할 월 집계 결과다. */
@Getter
@Builder
public class MonthlyStatisticsView {
    private String month;
    private MonthlySummary summary;
    private MonthlyBudget budget;
    private BigDecimal remainingBudget;
    private int budgetUsagePercent;
    private boolean overBudget;
    private List<CategorySummary> incomeCategories;
    private List<CategorySummary> expenseCategories;
}
