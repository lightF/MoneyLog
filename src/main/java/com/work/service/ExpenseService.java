package com.work.service;

import com.work.domain.Expense;
import com.work.domain.TransactionType;
import com.work.dto.ExpenseForm;
import com.work.dto.PageResult;
import com.work.dto.TransactionSearchCriteria;
import com.work.mapper.ExpenseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ExpenseService {
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");
    private final ExpenseMapper expenseMapper;
    private final CategoryService categoryService;

    public ExpenseService(ExpenseMapper expenseMapper, CategoryService categoryService) {
        this.expenseMapper = expenseMapper;
        this.categoryService = categoryService;
    }

    /** 세션 회원의 조건 검색 결과와 전체 건수를 조회해 페이징 결과로 반환한다. */
    public PageResult<Expense> search(Long memberId, TransactionSearchCriteria criteria) {
        criteria.normalize();
        return new PageResult<>(expenseMapper.search(memberId, criteria), expenseMapper.count(memberId, criteria),
                criteria.getPage(), criteria.getSize());
    }

    /** 지출 ID와 회원 ID가 모두 일치하는 한 건을 반환하며, 타인 데이터는 찾지 못한 것으로 처리한다. */
    public Expense getOwned(Long memberId, Long expenseId) {
        Expense expense = expenseMapper.findOwnedById(expenseId, memberId);
        if (expense == null) throw new IllegalArgumentException("지출 내역을 찾을 수 없습니다.");
        return expense;
    }

    /** 금액·메모·카테고리 소유권을 검증하고 세션 회원 ID로 지출을 등록한다. */
    @Transactional
    public Long create(Long memberId, ExpenseForm form) {
        validate(memberId, form);
        Expense expense = toExpense(memberId, null, form);
        if (expenseMapper.insert(expense) != 1) throw new IllegalStateException("지출 등록에 실패했습니다.");
        return expense.getId();
    }

    /** WHERE절에 ID와 MEMBER_ID를 함께 사용해 본인 지출만 수정한다. */
    @Transactional
    public void update(Long memberId, Long expenseId, ExpenseForm form) {
        getOwned(memberId, expenseId);
        validate(memberId, form);
        if (expenseMapper.update(toExpense(memberId, expenseId, form)) != 1) {
            throw new IllegalStateException("지출 수정에 실패했습니다.");
        }
    }

    /** 세션 회원이 소유한 지출만 삭제하며, 삭제 건수가 0이면 존재하지 않는 데이터로 처리한다. */
    @Transactional
    public void delete(Long memberId, Long expenseId) {
        if (expenseMapper.delete(expenseId, memberId) != 1) {
            throw new IllegalArgumentException("지출 내역을 찾을 수 없습니다.");
        }
    }

    public List<Expense> recent(Long memberId, int limit) {
        return expenseMapper.findRecent(memberId, limit);
    }

    private void validate(Long memberId, ExpenseForm form) {
        if (form.getDate() == null) throw new IllegalArgumentException("지출 날짜를 입력해 주세요.");
        if (form.getAmount() == null || form.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("금액은 0보다 커야 합니다.");
        }
        if (form.getAmount().scale() > 2 || form.getAmount().compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("금액은 정수 13자리, 소수 2자리 이하로 입력해 주세요.");
        }
        if (form.getMemo() != null && form.getMemo().length() > 200) {
            throw new IllegalArgumentException("내용은 200자 이하로 입력해 주세요.");
        }
        categoryService.validateOwnedCategory(memberId, form.getCategoryId(), TransactionType.EXPENSE);
    }

    private Expense toExpense(Long memberId, Long id, ExpenseForm form) {
        Expense expense = new Expense();
        expense.setId(id);
        expense.setMemberId(memberId);
        expense.setExpenseDate(form.getDate());
        expense.setAmount(form.getAmount());
        expense.setCategoryId(form.getCategoryId());
        expense.setMemo(form.getMemo() == null ? null : form.getMemo().trim());
        return expense;
    }
}
