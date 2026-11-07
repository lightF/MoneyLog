package com.work.domain;

import lombok.Data;

/** 웹 회원가입 form 전용 DTO (DB 컬럼과 1:1 일치할 필요 없음) */
@Data
public class SignupForm {
    private String loginId;
    private String password;
    private String passwordConfirm;
}
