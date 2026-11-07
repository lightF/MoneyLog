package com.work.controller;

import com.work.config.SessionKeys;
import com.work.domain.TransactionType;
import com.work.dto.CategoryForm;
import com.work.service.CategoryService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        prepare(session, model);
        if (!model.containsAttribute("form")) model.addAttribute("form", new CategoryForm());
        return "categories/list";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CategoryForm form, BindingResult bindingResult,
                         HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepare(session, model);
            return "categories/list";
        }
        try {
            categoryService.create(memberId(session), form);
            redirectAttributes.addFlashAttribute("success", "카테고리를 등록했습니다.");
            return "redirect:/categories";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("category.failed", e.getMessage());
            prepare(session, model);
            return "categories/list";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(memberId(session), id);
            redirectAttributes.addFlashAttribute("success", "카테고리를 삭제했습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categories";
    }

    /** 세션 회원 소유권과 이름 중복을 Service에서 확인한 뒤 카테고리 이름을 수정한다. */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @RequestParam String name,
                         HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            categoryService.updateName(memberId(session), id, name);
            redirectAttributes.addFlashAttribute("success", "카테고리를 수정했습니다.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categories";
    }

    private void prepare(HttpSession session, Model model) {
        Long memberId = memberId(session);
        model.addAttribute("incomeCategories", categoryService.list(memberId, TransactionType.INCOME));
        model.addAttribute("expenseCategories", categoryService.list(memberId, TransactionType.EXPENSE));
        model.addAttribute("types", TransactionType.values());
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
