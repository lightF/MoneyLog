package com.work.controller;

import com.work.config.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** 루트 URL을 로그인 상태에 맞는 첫 화면으로 연결한다. */
@Controller
public class HomeController {
    @GetMapping("/")
    public String home(HttpSession session) {
        return session.getAttribute(SessionKeys.LOGIN_MEMBER_ID) == null ? "redirect:/login" : "redirect:/dashboard";
    }
}
