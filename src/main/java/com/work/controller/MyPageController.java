package com.work.controller;

import com.work.config.SessionKeys;
import com.work.domain.Member;
import com.work.dto.PasswordChangeForm;
import com.work.dto.ProfileForm;
import com.work.service.MemberService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mypage")
public class MyPageController {
    private final MemberService memberService;

    public MyPageController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public String page(HttpSession session, Model model) {
        Member member = memberService.getMember(memberId(session));
        ProfileForm profile = new ProfileForm();
        profile.setName(member.getName());
        profile.setEmail(member.getEmail());
        model.addAttribute("member", member);
        model.addAttribute("profileForm", profile);
        model.addAttribute("passwordForm", new PasswordChangeForm());
        return "mypage/index";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult bindingResult, HttpSession session, Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("member", memberService.getMember(memberId(session)));
            model.addAttribute("passwordForm", new PasswordChangeForm());
            return "mypage/index";
        }
        try {
            memberService.updateProfile(memberId(session), form);
            session.setAttribute(SessionKeys.LOGIN_MEMBER_NAME, form.getName().trim());
            redirectAttributes.addFlashAttribute("success", "회원 정보를 수정했습니다.");
            return "redirect:/mypage";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("profile.failed", e.getMessage());
            model.addAttribute("member", memberService.getMember(memberId(session)));
            model.addAttribute("passwordForm", new PasswordChangeForm());
            return "mypage/index";
        }
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordChangeForm form,
                                 BindingResult bindingResult, HttpSession session, Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareProfile(session, model);
            return "mypage/index";
        }
        try {
            memberService.changePassword(memberId(session), form);
            redirectAttributes.addFlashAttribute("success", "비밀번호를 변경했습니다.");
            return "redirect:/mypage";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("password.failed", e.getMessage());
            prepareProfile(session, model);
            return "mypage/index";
        }
    }

    private void prepareProfile(HttpSession session, Model model) {
        Member member = memberService.getMember(memberId(session));
        ProfileForm profile = new ProfileForm();
        profile.setName(member.getName());
        profile.setEmail(member.getEmail());
        model.addAttribute("member", member);
        model.addAttribute("profileForm", profile);
    }

    private Long memberId(HttpSession session) {
        return (Long) session.getAttribute(SessionKeys.LOGIN_MEMBER_ID);
    }
}
