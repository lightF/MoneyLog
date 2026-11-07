package com.work.service;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** 회원가입 아이디와 비밀번호의 공통 형식을 검사한다. */
@Component
public class LoginValidator {
    private static final Pattern LOGIN_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_]{5,20}$");
    private static final int BCRYPT_MAX_BYTES = 72;

    /** @return 영문·숫자·밑줄로 구성된 5~20자 아이디이면 true */
    public boolean checkLoginId(String loginId) {
        return loginId != null && LOGIN_ID_PATTERN.matcher(loginId).matches();
    }

    /** @return 8자 이상이며 BCrypt 한계인 UTF-8 72바이트 이하이면 true */
    public boolean checkPassword(String password) {
        return password != null && !password.isBlank() && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
    }
}
