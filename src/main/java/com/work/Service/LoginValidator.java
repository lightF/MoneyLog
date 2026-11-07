package com.work.Service;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@Component
public class LoginValidator {

    // 아이디는 공백 없이 영문, 숫자, 밑줄만 허용한다.
    private static final Pattern LOGIN_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_]{5,20}$");

    // BCrypt는 72바이트 이후의 입력을 구분하지 않으므로 저장 전에 길이를 제한한다.
    private static final int BCRYPT_MAX_BYTES = 72;

    public boolean checkLoginId(String loginId) {
        return loginId != null && LOGIN_ID_PATTERN.matcher(loginId).matches();
    }

    public boolean checkPassword(String password) {
        // 한글처럼 UTF-8에서 여러 바이트를 사용하는 문자도 있어 byte 길이를 함께 검사한다.
        return password != null
                && !password.isBlank()
                && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
    }
}
