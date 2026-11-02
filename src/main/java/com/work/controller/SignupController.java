package com.work.controller;

import com.work.Service.SignupService;
import com.work.domain.Work;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class SignupController {

    private final SignupService signupService;

    public SignupController(SignupService signupService) {
        this.signupService = signupService;
    }

    // 회원가입 화면
    @GetMapping("/signup")
    public String signupPage(
            @RequestParam(name = "success", required = false)
            String success, Model model) {

        if ("1".equals(success)) {
            model.addAttribute("success",
                    "회원가입이 완료되었습니다. 로그인해 주세요.");
        }

        return "signup";
    }

    // 회원가입 처리
    @PostMapping("/practice/work/register")
    public String register(@ModelAttribute Work work, Model model) {

        try {
            signupService.register(work);
            return "redirect:/signup?success=1";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("loginId", work.getLoginId());
            model.addAttribute("deptId", work.getDeptId());

            return "signup";
        }
    }
}