package com.work.controller;

import com.work.config.SessionKeys;
import com.work.domain.Member;
import com.work.dto.LoginForm;
import com.work.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final MemberService memberService;

    public LoginController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * 로그인 화면을 표시한다.
     * 회원가입·인증 필요·로그아웃 결과에 따라 안내 메시지를 함께 표시한다.
     *
     * @return templates/login.html을 의미하는 뷰 이름
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String registered,
                            @RequestParam(required = false) String required,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (!model.containsAttribute("form")) model.addAttribute("form", new LoginForm());
        if (registered != null) model.addAttribute("success", "회원가입이 완료되었습니다. 로그인해 주세요.");
        if (required != null) model.addAttribute("error", "로그인이 필요한 화면입니다.");
        if (logout != null) model.addAttribute("success", "안전하게 로그아웃되었습니다.");
        return "login";
    }

    /** 인증 성공 시 기존 세션을 폐기하고 새 세션에 회원 ID와 표시 이름만 저장한다. */
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("form") LoginForm form, BindingResult bindingResult,
                        HttpServletRequest request) {
        if (bindingResult.hasErrors()) return "login";
        try {
            Member member = memberService.authenticate(form.getLoginId(), form.getPassword());
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) oldSession.invalidate();
            HttpSession loginSession = request.getSession(true);
            loginSession.setAttribute(SessionKeys.LOGIN_MEMBER_ID, member.getId());
            loginSession.setAttribute(SessionKeys.LOGIN_MEMBER_NAME, member.getName());
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("login.failed", e.getMessage());
            return "login";
        }
    }

    /** 로그아웃 시 세션 전체를 폐기해 인증 정보를 제거한다. */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=1";
    }
}
