package com.work.service;

import com.work.domain.MonthlyBudget;
import com.work.dto.BudgetForm;
import com.work.mapper.BudgetMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Service
public class BudgetService {
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");
    private final BudgetMapper budgetMapper;

    public BudgetService(BudgetMapper budgetMapper) {
        this.budgetMapper = budgetMapper;
    }

    public MonthlyBudget get(Long memberId, YearMonth month) {
        return budgetMapper.findByMonth(memberId, month.atDay(1));
    }

    /** 같은 회원/월 예산이 있으면 수정하고 없으면 새로 등록한다. */
    @Transactional
    public void save(Long memberId, BudgetForm form) {
        YearMonth month = parseMonth(form.getMonth());
        if (form.getAmount() == null || form.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("예산은 0보다 커야 합니다.");
        }
        if (form.getAmount().scale() > 2 || form.getAmount().compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("예산은 정수 13자리, 소수 2자리 이하로 입력해 주세요.");
        }
        LocalDate budgetMonth = month.atDay(1);
        MonthlyBudget budget = budgetMapper.findByMonth(memberId, budgetMonth);
        if (budget == null) {
            budget = new MonthlyBudget();
            budget.setMemberId(memberId);
            budget.setBudgetMonth(budgetMonth);
            budget.setAmount(form.getAmount());
            if (budgetMapper.insert(budget) != 1) throw new IllegalStateException("예산 등록에 실패했습니다.");
        } else {
            budget.setAmount(form.getAmount());
            if (budgetMapper.update(budget) != 1) throw new IllegalStateException("예산 수정에 실패했습니다.");
        }
    }

    public YearMonth parseMonth(String value) {
        try {
            return value == null || value.isBlank() ? YearMonth.now() : YearMonth.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("월 형식은 yyyy-MM이어야 합니다.");
        }
    }
}
