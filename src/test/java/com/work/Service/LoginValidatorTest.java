package com.work.Service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginValidatorTest {

    private final LoginValidator validator = new LoginValidator();

    @Test
    void loginIdAllowsLettersNumbersAndUnderscore() {
        assertTrue(validator.checkLoginId("user_01"));
        assertFalse(validator.checkLoginId("user 01"));
        assertFalse(validator.checkLoginId("abcd"));
    }

    @Test
    void passwordMustFitBcryptLimit() {
        assertTrue(validator.checkPassword("password123"));
        assertFalse(validator.checkPassword("short"));
        assertFalse(validator.checkPassword("가".repeat(25)));
    }
}
