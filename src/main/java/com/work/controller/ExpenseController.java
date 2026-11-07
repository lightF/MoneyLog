package com.work.controller;

import com.work.config.SessionKeys;
import com.work.domain.Expense;
import com.work.domain.TransactionType;
import com.work.dto.ExpenseForm;
import com.work.dto.TransactionSearchCriteria;
import com.work.service.CategoryService;
import com.work.service.ExpenseService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;
    private final CategoryService categoryService;

    public ExpenseController(ExpenseService expenseService, CategoryService categoryService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") TransactionSearchCriteria criteria, HttpSession session, Model model) {
        Long memberId = memberId(session);
        model.addAttribute("result", expenseService.search(memberId, criteria));
        model.addAttribute("categories", categoryService.list(memberId, TransactionType.EXPENSE));
        return "expenses/list";
    }

    @GetMapping("/new")
    public String createForm(HttpSession session, Model model) {
        ExpenseForm form = new ExpenseForm();
        form.setDate(LocalDate.now());
        model.addAttribute("form", form);
        prepareForm(session, model, "지출 등록", "/expenses");
        return "expenses/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ExpenseForm form, BindingResult bindingResult,
                         HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(session, model, "지출 등록", "/expenses");
            return "expenses/form";
        }
        try {
            expenseService.create(memberId(session), form);
            redirectAttributes.addFlashAttribute("success", "지출을 등록했습니다.");
            return "redirect:/expenses";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("expense.failed", e.getMessage());
            prepareForm(session, model, "지출 등록", "/expenses");
            return "expenses/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        Expense expense = expenseService.getOwned(memberId(session), id);
        ExpenseForm form = new ExpenseForm();
        form.setDate(expense.getExpenseDate());
        form.setAmount(expense.getAmount());
        form.setCategoryId(expense.getCategoryId());
        form.setMemo(expense.getMemo());
        model.addAttribute("form", form);
        prepareForm(session, model, "지출 수정", "/expenses/" + id);
        return "expenses/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ExpenseForm form,
                         BindingResult bindingResult, HttpSession session, Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(session, model, "지출 수정", "/expenses/" + id);
            return "expenses/form";
        }
        try {
            expenseService.update(memberId(session), id, form);
            redirectAttributes.addFlashAttribute("success", "지출을 수정했습니다.");
            return "redirect:/expenses";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("expense.failed", e.getMessage());
            prepareForm(session, model, "지출 수정", "/expenses/" + id);
            return "expenses/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        expenseService.delete(memberId(session), id);
        redirectAttributes.addFlashAttribute("success", "지출을 삭제했습니다.");
        return "redirect:/expenses";
    }

    private void prepareForm(HttpSession session, Model model, String title, String action) {
        model.addAttribute("categories", categoryService.list(memberId(session), TransactionType.EXPENSE));
        model.addAttribute("title", title);
        model.addAttribute("formAction", action);
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
