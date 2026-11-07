package com.work.domain;

import lombok.Data;

import java.math.BigDecimal;

/** 월별 통계 화면의 카테고리별 합계 한 행이다. */
@Data
public class CategorySummary {
    private Long categoryId;
    private String categoryName;
    private BigDecimal totalAmount;
}
