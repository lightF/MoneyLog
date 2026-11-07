package com.work.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 지출 한 건과 목록 화면에 필요한 카테고리명을 함께 담는다. */
@Data
public class Expense {
    private Long id;
    private Long memberId;
    private LocalDate expenseDate;
    private BigDecimal amount;
    private Long categoryId;
    private String categoryName;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
