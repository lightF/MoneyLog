package com.work.domain;

import lombok.Data;

import java.math.BigDecimal;

/** 대시보드와 통계 화면에서 사용하는 월 합계 결과다. */
@Data
public class MonthlySummary {
    private BigDecimal incomeTotal = BigDecimal.ZERO;
    private BigDecimal expenseTotal = BigDecimal.ZERO;

    /** @return 월 수입에서 월 지출을 뺀 잔액 */
    public BigDecimal getBalance() {
        return incomeTotal.subtract(expenseTotal);
    }
}
