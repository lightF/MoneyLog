package com.work.controller;

import com.work.config.SessionKeys;
import com.work.service.BudgetService;
import com.work.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;

@Controller
@RequestMapping("/statistics")
public class StatisticsController {
    private final StatisticsService statisticsService;
    private final BudgetService budgetService;

    public StatisticsController(StatisticsService statisticsService, BudgetService budgetService) {
        this.statisticsService = statisticsService;
        this.budgetService = budgetService;
    }

    @GetMapping
    public String page(@RequestParam(required = false) String month, HttpSession session, Model model) {
        YearMonth selected = budgetService.parseMonth(month);
        model.addAttribute("statistics", statisticsService.getMonthlyStatistics(memberId(session), selected));
        return "statistics/index";
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
