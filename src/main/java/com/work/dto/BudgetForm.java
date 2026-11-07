package com.work.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** 월 예산 설정 화면 입력값이다. month는 yyyy-MM 형식으로 받는다. */
@Data
public class BudgetForm {
    @NotBlank(message = "예산 월을 선택해 주세요.")
    private String month;

    @NotNull(message = "예산 금액을 입력해 주세요.")
    @DecimalMin(value = "0.01", message = "예산은 0보다 커야 합니다.")
    @Digits(integer = 13, fraction = 2, message = "예산은 정수 13자리, 소수 2자리 이하로 입력해 주세요.")
    private BigDecimal amount;
}
