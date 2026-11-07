package com.work.controller;

import com.work.Service.WorkService;
import com.work.domain.SignupForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller // REST가 아닌 Thymeleaf HTML 화면을 반환
public class SignupController {

    private final WorkService workService;

    public SignupController(WorkService workService) {
        this.workService = workService;
    }

    @GetMapping("/signup")
    public String signupPage(@RequestParam(name = "created", required = false) String created,
                             Model model) {
        // th:object="${form}"으로 입력값을 연결할 빈 폼 객체를 화면에 전달한다.
        model.addAttribute("form", new SignupForm());

        // POST 처리 후 새로고침으로 회원이 중복 등록되지 않도록 Redirect 방식을 사용한다.
        if (created != null) {
            model.addAttribute("success", "회원가입이 완료되었습니다.");
        }
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@ModelAttribute("form") SignupForm form, Model model) {
        try {
            // 검증, 중복 확인, 암호화, DB 저장은 서비스 계층에서 한 번에 처리한다.
            workService.signup(form.getLoginId(), form.getPassword(), form.getPasswordConfirm());
            return "redirect:/signup?created=1";
        } catch (IllegalArgumentException e) {
            // 비밀번호를 다시 화면으로 전달하지 않는다.
            form.setPassword(null);
            form.setPasswordConfirm(null);
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
    }
}
