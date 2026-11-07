package com.work.domain;

/** 가계부 카테고리의 수입/지출 구분값이다. DB에는 enum 이름 그대로 저장한다. */
public enum TransactionType {
    INCOME("수입"),
    EXPENSE("지출");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
