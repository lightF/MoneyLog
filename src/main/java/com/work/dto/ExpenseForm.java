package com.work.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 지출 등록·수정 화면의 입력값이다. memberId는 세션에서 얻으므로 포함하지 않는다. */
@Data
public class ExpenseForm {
    @NotNull(message = "지출 날짜를 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @NotNull(message = "금액을 입력해 주세요.")
    @DecimalMin(value = "0.01", message = "금액은 0보다 커야 합니다.")
    @Digits(integer = 13, fraction = 2, message = "금액은 정수 13자리, 소수 2자리 이하로 입력해 주세요.")
    private BigDecimal amount;

    @NotNull(message = "카테고리를 선택해 주세요.")
    private Long categoryId;

    @Size(max = 200, message = "내용은 200자 이하로 입력해 주세요.")
    private String memo;
}
