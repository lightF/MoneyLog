package com.work.dto;

import com.work.domain.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 회원이 추가하는 카테고리 입력값이다. */
@Data
public class CategoryForm {
    @NotNull(message = "카테고리 구분을 선택해 주세요.")
    private TransactionType type;

    @NotBlank(message = "카테고리명을 입력해 주세요.")
    @Size(max = 40, message = "카테고리명은 40자 이하로 입력해 주세요.")
    private String name;
}
