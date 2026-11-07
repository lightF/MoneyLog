package com.work;

import com.work.domain.Category;
import com.work.domain.TransactionType;
import com.work.dto.*;
import com.work.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** H2 PostgreSQL 호환 모드에서 Controller 아래 전체 Service→Mapper→XML→DB 흐름을 검증한다. */
@SpringBootTest
@Transactional
class MoneyLogIntegrationTests {
    @Autowired MemberService memberService;
    @Autowired CategoryService categoryService;
    @Autowired IncomeService incomeService;
    @Autowired ExpenseService expenseService;
    @Autowired BudgetService budgetService;
    @Autowired StatisticsService statisticsService;

    @Test
    void 회원가입_로그인_기본카테고리_생성을_검증한다() {
        Long memberId = memberService.signup(signup("member01", "member01@example.com"));

        assertNotNull(memberId);
        assertEquals(memberId, memberService.authenticate("member01", "password123").getId());
        assertFalse(categoryService.list(memberId, TransactionType.INCOME).isEmpty());
        assertFalse(categoryService.list(memberId, TransactionType.EXPENSE).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> memberService.signup(signup("member01", "other@example.com")));
    }

    @Test
    void 수입지출_소유권_예산_월통계를_검증한다() {
        Long ownerId = memberService.signup(signup("owner01", "owner@example.com"));
        Long otherId = memberService.signup(signup("other01", "other@example.com"));
        List<Category> incomeCategories = categoryService.list(ownerId, TransactionType.INCOME);
        List<Category> expenseCategories = categoryService.list(ownerId, TransactionType.EXPENSE);

        Category renamedCategory = incomeCategories.get(0);
        categoryService.updateName(ownerId, renamedCategory.getId(), "월급");
        assertEquals("월급", categoryService.list(ownerId, TransactionType.INCOME).stream()
                .filter(category -> category.getId().equals(renamedCategory.getId()))
                .findFirst().orElseThrow().getName());
        assertThrows(IllegalArgumentException.class,
                () -> categoryService.updateName(otherId, renamedCategory.getId(), "타인 수정"));

        IncomeForm incomeForm = new IncomeForm();
        incomeForm.setDate(LocalDate.now());
        incomeForm.setAmount(new BigDecimal("1000000"));
        incomeForm.setCategoryId(incomeCategories.get(0).getId());
        incomeForm.setMemo("급여");
        Long incomeId = incomeService.create(ownerId, incomeForm);
        incomeForm.setAmount(new BigDecimal("10.123"));
        assertThrows(IllegalArgumentException.class, () -> incomeService.create(ownerId, incomeForm));
        incomeForm.setAmount(new BigDecimal("1000000"));

        ExpenseForm expenseForm = new ExpenseForm();
        expenseForm.setDate(LocalDate.now());
        expenseForm.setAmount(new BigDecimal("300000"));
        expenseForm.setCategoryId(expenseCategories.get(0).getId());
        expenseForm.setMemo("생활비");
        Long expenseId = expenseService.create(ownerId, expenseForm);

        assertEquals(1, incomeService.search(ownerId, new TransactionSearchCriteria()).getTotalCount());
        assertEquals(1, expenseService.search(ownerId, new TransactionSearchCriteria()).getTotalCount());
        assertThrows(IllegalArgumentException.class, () -> incomeService.getOwned(otherId, incomeId));
        assertThrows(IllegalArgumentException.class, () -> expenseService.getOwned(otherId, expenseId));

        BudgetForm budgetForm = new BudgetForm();
        budgetForm.setMonth(YearMonth.now().toString());
        budgetForm.setAmount(new BigDecimal("500000"));
        budgetService.save(ownerId, budgetForm);

        MonthlyStatisticsView statistics = statisticsService.getMonthlyStatistics(ownerId, YearMonth.now());
        assertEquals(0, statistics.getSummary().getIncomeTotal().compareTo(new BigDecimal("1000000")));
        assertEquals(0, statistics.getSummary().getExpenseTotal().compareTo(new BigDecimal("300000")));
        assertEquals(60, statistics.getBudgetUsagePercent());
        assertFalse(statistics.isOverBudget());

        incomeService.delete(ownerId, incomeId);
        expenseService.delete(ownerId, expenseId);
        assertEquals(0, incomeService.search(ownerId, new TransactionSearchCriteria()).getTotalCount());
        assertEquals(0, expenseService.search(ownerId, new TransactionSearchCriteria()).getTotalCount());
    }

    private SignupForm signup(String loginId, String email) {
        SignupForm form = new SignupForm();
        form.setLoginId(loginId);
        form.setName("테스트 회원");
        form.setEmail(email);
        form.setPassword("password123");
        form.setPasswordConfirm("password123");
        return form;
    }
}
