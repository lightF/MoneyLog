package com.work.controller;

import com.work.config.SessionKeys;
import com.work.domain.MonthlyBudget;
import com.work.dto.BudgetForm;
import com.work.service.BudgetService;
import com.work.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;

@Controller
@RequestMapping("/budgets")
public class BudgetController {
    private final BudgetService budgetService;
    private final StatisticsService statisticsService;

    public BudgetController(BudgetService budgetService, StatisticsService statisticsService) {
        this.budgetService = budgetService;
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public String page(@RequestParam(required = false) String month, HttpSession session, Model model) {
        YearMonth selected = budgetService.parseMonth(month);
        MonthlyBudget budget = budgetService.get(memberId(session), selected);
        BudgetForm form = new BudgetForm();
        form.setMonth(selected.toString());
        if (budget != null) form.setAmount(budget.getAmount());
        model.addAttribute("form", form);
        model.addAttribute("statistics", statisticsService.getMonthlyStatistics(memberId(session), selected));
        return "budgets/index";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") BudgetForm form, BindingResult bindingResult,
                       HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            YearMonth month = budgetService.parseMonth(form.getMonth());
            model.addAttribute("statistics", statisticsService.getMonthlyStatistics(memberId(session), month));
            return "budgets/index";
        }
        budgetService.save(memberId(session), form);
        redirectAttributes.addFlashAttribute("success", "월 예산을 저장했습니다.");
        return "redirect:/budgets?month=" + form.getMonth();
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
