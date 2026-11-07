package com.work.controller;

import com.work.config.SessionKeys;
import com.work.dto.MonthlyStatisticsView;
import com.work.dto.PageResult;
import com.work.dto.TransactionSearchCriteria;
import com.work.domain.Expense;
import com.work.domain.Income;
import com.work.service.BudgetService;
import com.work.service.ExpenseService;
import com.work.service.IncomeService;
import com.work.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@Tag(name = "MoneyLog 조회 API", description = "로그인 회원 본인의 가계부 데이터 조회")
@RestController
@RequestMapping("/api")
public class FinanceApiController {
    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final StatisticsService statisticsService;
    private final BudgetService budgetService;

    public FinanceApiController(IncomeService incomeService, ExpenseService expenseService,
                                StatisticsService statisticsService, BudgetService budgetService) {
        this.incomeService = incomeService;
        this.expenseService = expenseService;
        this.statisticsService = statisticsService;
        this.budgetService = budgetService;
    }

    @Operation(summary = "수입 조건 검색", description = "세션 회원의 수입만 페이징해서 반환합니다.")
    @GetMapping("/incomes")
    public PageResult<Income> incomes(@ModelAttribute TransactionSearchCriteria criteria, HttpSession session) {
        return incomeService.search(memberId(session), criteria);
    }

    @Operation(summary = "지출 조건 검색", description = "세션 회원의 지출만 페이징해서 반환합니다.")
    @GetMapping("/expenses")
    public PageResult<Expense> expenses(@ModelAttribute TransactionSearchCriteria criteria, HttpSession session) {
        return expenseService.search(memberId(session), criteria);
    }

    @Operation(summary = "월별 통계 조회", description = "yyyy-MM 월의 합계, 잔액, 예산, 카테고리별 통계를 반환합니다.")
    @GetMapping("/statistics")
    public MonthlyStatisticsView statistics(@RequestParam(required = false) String month, HttpSession session) {
        return statisticsService.getMonthlyStatistics(memberId(session), budgetService.parseMonth(month));
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
