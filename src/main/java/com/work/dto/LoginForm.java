package com.work.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 로그인 화면에서 전달받는 아이디와 원문 비밀번호다. */
@Data
public class LoginForm {
    @NotBlank(message = "아이디를 입력해 주세요.")
    private String loginId;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    private String password;
}
