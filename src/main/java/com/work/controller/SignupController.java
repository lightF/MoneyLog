package com.work.controller;

import com.work.dto.SignupForm;
import com.work.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class SignupController {

    private final MemberService memberService;

    public SignupController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * 회원가입 화면을 표시한다.
     *
     * @param created 회원가입 완료 후 리다이렉트됐는지 나타내는 선택값
     * @param model Thymeleaf 화면에 폼 객체와 메시지를 전달하는 객체
     * @return templates/signup.html을 의미하는 뷰 이름
     */
    @GetMapping("/signup")
    public String signupPage(Model model) {
        if (!model.containsAttribute("form")) model.addAttribute("form", new SignupForm());
        return "signup";
    }

    /**
     * 사용자가 제출한 회원가입 정보를 처리한다.
     * 실제 입력 검증, 중복 확인, 비밀번호 암호화와 DB 저장은 MemberService에 위임한다.
     * 실패 시 비밀번호는 화면으로 돌려보내지 않고 오류 메시지만 전달한다.
     *
     * @param form 아이디, 비밀번호, 비밀번호 확인값을 담은 화면 전용 DTO
     * @param model 검증 오류를 회원가입 화면에 전달하는 객체
     * @return 성공하면 중복 제출 방지를 위한 리다이렉트 URL, 실패하면 signup 뷰
     */
    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("form") SignupForm form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) return "signup";
        try {
            memberService.signup(form);
            return "redirect:/login?registered=1";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("signup.failed", e.getMessage());
            return "signup";
        }
    }
}
