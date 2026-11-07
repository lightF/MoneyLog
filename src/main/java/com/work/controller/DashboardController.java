package com.work.controller;

import com.work.config.SessionKeys;
import com.work.service.ExpenseService;
import com.work.service.IncomeService;
import com.work.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.YearMonth;

@Controller
public class DashboardController {
    private final StatisticsService statisticsService;
    private final IncomeService incomeService;
    private final ExpenseService expenseService;

    public DashboardController(StatisticsService statisticsService, IncomeService incomeService, ExpenseService expenseService) {
        this.statisticsService = statisticsService;
        this.incomeService = incomeService;
        this.expenseService = expenseService;
    }

    /** 현재 월 요약, 예산 상태, 최근 수입·지출을 대시보드에 제공한다. */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long memberId = memberId(session);
        model.addAttribute("statistics", statisticsService.getMonthlyStatistics(memberId, YearMonth.now()));
        model.addAttribute("recentIncomes", incomeService.recent(memberId, 5));
        model.addAttribute("recentExpenses", expenseService.recent(memberId, 5));
        return "dashboard";
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
