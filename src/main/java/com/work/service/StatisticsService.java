package com.work.service;

import com.work.domain.MonthlyBudget;
import com.work.domain.MonthlySummary;
import com.work.dto.MonthlyStatisticsView;
import com.work.mapper.StatisticsMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
public class StatisticsService {
    private final StatisticsMapper statisticsMapper;
    private final BudgetService budgetService;

    public StatisticsService(StatisticsMapper statisticsMapper, BudgetService budgetService) {
        this.statisticsMapper = statisticsMapper;
        this.budgetService = budgetService;
    }

    /**
     * 선택 월의 수입·지출 합계, 잔액, 카테고리별 합계와 예산 상태를 계산한다.
     * 월 범위는 시작일 이상, 다음 달 시작일 미만으로 처리해 시간 경계 오류를 피한다.
     */
    public MonthlyStatisticsView getMonthlyStatistics(Long memberId, YearMonth month) {
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.plusMonths(1).atDay(1);
        MonthlySummary summary = new MonthlySummary();
        summary.setIncomeTotal(zeroIfNull(statisticsMapper.sumIncome(memberId, startDate, endDate)));
        summary.setExpenseTotal(zeroIfNull(statisticsMapper.sumExpense(memberId, startDate, endDate)));

        MonthlyBudget budget = budgetService.get(memberId, month);
        BigDecimal remaining = budget == null ? BigDecimal.ZERO : budget.getAmount().subtract(summary.getExpenseTotal());
        int usage = budget == null || budget.getAmount().compareTo(BigDecimal.ZERO) == 0 ? 0
                : summary.getExpenseTotal().multiply(BigDecimal.valueOf(100))
                .divide(budget.getAmount(), 0, RoundingMode.HALF_UP).intValue();

        return MonthlyStatisticsView.builder()
                .month(month.toString())
                .summary(summary)
                .budget(budget)
                .remainingBudget(remaining)
                .budgetUsagePercent(usage)
                .overBudget(budget != null && remaining.compareTo(BigDecimal.ZERO) < 0)
                .incomeCategories(statisticsMapper.incomeByCategory(memberId, startDate, endDate))
                .expenseCategories(statisticsMapper.expenseByCategory(memberId, startDate, endDate))
                .build();
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
