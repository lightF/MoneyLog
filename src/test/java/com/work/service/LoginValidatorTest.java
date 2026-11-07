package com.work.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginValidatorTest {
    private final LoginValidator validator = new LoginValidator();

    @Test
    void 아이디는_영문_숫자_밑줄_5자이상만_허용한다() {
        assertTrue(validator.checkLoginId("money_01"));
        assertFalse(validator.checkLoginId("abcd"));
        assertFalse(validator.checkLoginId("money log"));
    }

    @Test
    void 비밀번호는_8자이상_BCrypt_72바이트이하여야한다() {
        assertTrue(validator.checkPassword("password123"));
        assertFalse(validator.checkPassword("short"));
        assertFalse(validator.checkPassword("가".repeat(25)));
    }
}
