package com.work.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 회원이 월 단위로 설정한 지출 예산이다. budgetMonth는 항상 해당 월의 1일이다. */
@Data
public class MonthlyBudget {
    private Long id;
    private Long memberId;
    private LocalDate budgetMonth;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
