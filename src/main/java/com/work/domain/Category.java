package com.work.domain;

import lombok.Data;

import java.time.LocalDateTime;

/** 회원별 수입/지출 카테고리를 표현한다. */
@Data
public class Category {
    private Long id;
    private Long memberId;
    private TransactionType type;
    private String name;
    private boolean active;
    private LocalDateTime createdAt;
}
