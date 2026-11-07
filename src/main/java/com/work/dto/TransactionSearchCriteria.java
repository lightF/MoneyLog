package com.work.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** 수입·지출 목록의 날짜, 카테고리, 내용 검색 및 페이징 조건이다. */
@Data
public class TransactionSearchCriteria {
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;
    private Long categoryId;
    private String keyword;
    private int page = 1;
    private int size = 10;

    /** 잘못된 페이지 값을 안전한 범위로 보정한다. */
    public void normalize() {
        page = Math.min(Math.max(page, 1), 1_000_000);
        size = Math.min(Math.max(size, 5), 50);
        keyword = keyword == null ? null : keyword.trim();
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            LocalDate originalFrom = fromDate;
            fromDate = toDate;
            toDate = originalFrom;
        }
    }

    public int getOffset() {
        return (page - 1) * size;
    }
}
