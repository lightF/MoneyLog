package com.work.service;

import com.work.domain.Income;
import com.work.domain.TransactionType;
import com.work.dto.IncomeForm;
import com.work.dto.PageResult;
import com.work.dto.TransactionSearchCriteria;
import com.work.mapper.IncomeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class IncomeService {
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");
    private final IncomeMapper incomeMapper;
    private final CategoryService categoryService;

    public IncomeService(IncomeMapper incomeMapper, CategoryService categoryService) {
        this.incomeMapper = incomeMapper;
        this.categoryService = categoryService;
    }

    /** 세션 회원의 조건 검색 결과와 전체 건수를 조회해 페이징 결과로 반환한다. */
    public PageResult<Income> search(Long memberId, TransactionSearchCriteria criteria) {
        criteria.normalize();
        return new PageResult<>(incomeMapper.search(memberId, criteria), incomeMapper.count(memberId, criteria),
                criteria.getPage(), criteria.getSize());
    }

    /** 수입 ID와 회원 ID가 모두 일치하는 한 건을 반환하며, 타인 데이터는 찾지 못한 것으로 처리한다. */
    public Income getOwned(Long memberId, Long incomeId) {
        Income income = incomeMapper.findOwnedById(incomeId, memberId);
        if (income == null) throw new IllegalArgumentException("수입 내역을 찾을 수 없습니다.");
        return income;
    }

    /** 금액과 카테고리를 검증하고 로그인 회원 ID로 수입을 등록한다. */
    @Transactional
    public Long create(Long memberId, IncomeForm form) {
        validate(memberId, form);
        Income income = toIncome(memberId, null, form);
        if (incomeMapper.insert(income) != 1) throw new IllegalStateException("수입 등록에 실패했습니다.");
        return income.getId();
    }

    /** WHERE절에 ID와 MEMBER_ID를 함께 사용해 본인 수입만 수정한다. */
    @Transactional
    public void update(Long memberId, Long incomeId, IncomeForm form) {
        getOwned(memberId, incomeId);
        validate(memberId, form);
        if (incomeMapper.update(toIncome(memberId, incomeId, form)) != 1) {
            throw new IllegalStateException("수입 수정에 실패했습니다.");
        }
    }

    /** 세션 회원이 소유한 수입만 삭제하며, 삭제 건수가 0이면 존재하지 않는 데이터로 처리한다. */
    @Transactional
    public void delete(Long memberId, Long incomeId) {
        if (incomeMapper.delete(incomeId, memberId) != 1) {
            throw new IllegalArgumentException("수입 내역을 찾을 수 없습니다.");
        }
    }

    public List<Income> recent(Long memberId, int limit) {
        return incomeMapper.findRecent(memberId, limit);
    }

    private void validate(Long memberId, IncomeForm form) {
        if (form.getDate() == null) throw new IllegalArgumentException("수입 날짜를 입력해 주세요.");
        if (form.getAmount() == null || form.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("금액은 0보다 커야 합니다.");
        }
        if (form.getAmount().scale() > 2 || form.getAmount().compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("금액은 정수 13자리, 소수 2자리 이하로 입력해 주세요.");
        }
        if (form.getMemo() != null && form.getMemo().length() > 200) {
            throw new IllegalArgumentException("내용은 200자 이하로 입력해 주세요.");
        }
        categoryService.validateOwnedCategory(memberId, form.getCategoryId(), TransactionType.INCOME);
    }

    private Income toIncome(Long memberId, Long id, IncomeForm form) {
        Income income = new Income();
        income.setId(id);
        income.setMemberId(memberId);
        income.setIncomeDate(form.getDate());
        income.setAmount(form.getAmount());
        income.setCategoryId(form.getCategoryId());
        income.setMemo(form.getMemo() == null ? null : form.getMemo().trim());
        return income;
    }
}
