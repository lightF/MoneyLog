package com.work.controller;

import com.work.config.SessionKeys;
import com.work.domain.Income;
import com.work.domain.TransactionType;
import com.work.dto.IncomeForm;
import com.work.dto.TransactionSearchCriteria;
import com.work.service.CategoryService;
import com.work.service.IncomeService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/incomes")
public class IncomeController {
    private final IncomeService incomeService;
    private final CategoryService categoryService;

    public IncomeController(IncomeService incomeService, CategoryService categoryService) {
        this.incomeService = incomeService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") TransactionSearchCriteria criteria, HttpSession session, Model model) {
        Long memberId = memberId(session);
        model.addAttribute("result", incomeService.search(memberId, criteria));
        model.addAttribute("categories", categoryService.list(memberId, TransactionType.INCOME));
        return "incomes/list";
    }

    @GetMapping("/new")
    public String createForm(HttpSession session, Model model) {
        IncomeForm form = new IncomeForm();
        form.setDate(LocalDate.now());
        model.addAttribute("form", form);
        prepareForm(session, model, "수입 등록", "/incomes");
        return "incomes/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") IncomeForm form, BindingResult bindingResult,
                         HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(session, model, "수입 등록", "/incomes");
            return "incomes/form";
        }
        try {
            incomeService.create(memberId(session), form);
            redirectAttributes.addFlashAttribute("success", "수입을 등록했습니다.");
            return "redirect:/incomes";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("income.failed", e.getMessage());
            prepareForm(session, model, "수입 등록", "/incomes");
            return "incomes/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        Income income = incomeService.getOwned(memberId(session), id);
        IncomeForm form = new IncomeForm();
        form.setDate(income.getIncomeDate());
        form.setAmount(income.getAmount());
        form.setCategoryId(income.getCategoryId());
        form.setMemo(income.getMemo());
        model.addAttribute("form", form);
        prepareForm(session, model, "수입 수정", "/incomes/" + id);
        return "incomes/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") IncomeForm form,
                         BindingResult bindingResult, HttpSession session, Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(session, model, "수입 수정", "/incomes/" + id);
            return "incomes/form";
        }
        try {
            incomeService.update(memberId(session), id, form);
            redirectAttributes.addFlashAttribute("success", "수입을 수정했습니다.");
            return "redirect:/incomes";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("income.failed", e.getMessage());
            prepareForm(session, model, "수입 수정", "/incomes/" + id);
            return "incomes/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        incomeService.delete(memberId(session), id);
        redirectAttributes.addFlashAttribute("success", "수입을 삭제했습니다.");
        return "redirect:/incomes";
    }

    private void prepareForm(HttpSession session, Model model, String title, String action) {
        model.addAttribute("categories", categoryService.list(memberId(session), TransactionType.INCOME));
        model.addAttribute("title", title);
        model.addAttribute("formAction", action);
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
