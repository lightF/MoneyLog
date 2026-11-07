package com.work.service;

import com.work.domain.Member;
import com.work.domain.TransactionType;
import com.work.dto.PasswordChangeForm;
import com.work.dto.ProfileForm;
import com.work.dto.SignupForm;
import com.work.mapper.CategoryMapper;
import com.work.mapper.MemberMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 회원가입, 로그인, 회원 정보 변경을 담당한다. */
@Service
public class MemberService {
    private static final List<String> DEFAULT_INCOME_CATEGORIES = List.of("급여", "부수입", "용돈", "기타 수입");
    private static final List<String> DEFAULT_EXPENSE_CATEGORIES = List.of("식비", "교통", "주거", "쇼핑", "의료", "여가", "기타 지출");

    private final MemberMapper memberMapper;
    private final CategoryMapper categoryMapper;
    private final LoginValidator loginValidator;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberMapper memberMapper, CategoryMapper categoryMapper,
                         LoginValidator loginValidator, PasswordEncoder passwordEncoder) {
        this.memberMapper = memberMapper;
        this.categoryMapper = categoryMapper;
        this.loginValidator = loginValidator;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 회원가입 입력값을 검증하고 비밀번호를 BCrypt로 암호화한 뒤 회원과 기본 카테고리를 저장한다.
     * 어느 한 단계라도 실패하면 @Transactional에 의해 전체 작업을 롤백한다.
     *
     * @param form 회원가입 화면 입력값
     * @return 생성된 회원의 기본키
     */
    @Transactional
    public Long signup(SignupForm form) {
        String loginId = form.getLoginId() == null ? null : form.getLoginId().trim();
        String email = form.getEmail() == null ? null : form.getEmail().trim().toLowerCase();
        String name = form.getName() == null ? null : form.getName().trim();

        if (!loginValidator.checkLoginId(loginId)) {
            throw new IllegalArgumentException("아이디는 영문, 숫자, 밑줄(_) 5~20자로 입력해 주세요.");
        }
        if (!loginValidator.checkPassword(form.getPassword())) {
            throw new IllegalArgumentException("비밀번호는 8자 이상, 72바이트 이하로 입력해 주세요.");
        }
        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            throw new IllegalArgumentException("비밀번호 확인이 일치하지 않습니다.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름을 입력해 주세요.");
        }
        if (memberMapper.countByLoginId(loginId) > 0) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        if (memberMapper.countByEmail(email, null) > 0) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        Member member = new Member();
        member.setLoginId(loginId);
        member.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        member.setName(name);
        member.setEmail(email);
        if (memberMapper.insert(member) != 1 || member.getId() == null) {
            throw new IllegalStateException("회원가입 처리에 실패했습니다.");
        }

        categoryMapper.insertDefaults(member.getId(), TransactionType.INCOME, DEFAULT_INCOME_CATEGORIES);
        categoryMapper.insertDefaults(member.getId(), TransactionType.EXPENSE, DEFAULT_EXPENSE_CATEGORIES);
        return member.getId();
    }

    /**
     * 아이디로 회원을 찾고 BCrypt 해시를 비교한다. 실패 사유는 노출하지 않고 같은 메시지를 사용한다.
     *
     * @return 인증 성공한 회원
     */
    public Member authenticate(String loginId, String password) {
        Member member = memberMapper.findByLoginId(loginId == null ? null : loginId.trim());
        if (member == null || password == null || !passwordEncoder.matches(password, member.getPasswordHash())) {
            throw new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        return member;
    }

    public Member getMember(Long memberId) {
        Member member = memberMapper.findById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("회원 정보를 찾을 수 없습니다.");
        }
        return member;
    }

    /** 세션 회원 ID를 조건으로 이름과 이메일만 수정한다. */
    @Transactional
    public void updateProfile(Long memberId, ProfileForm form) {
        String name = form.getName().trim();
        String email = form.getEmail().trim().toLowerCase();
        if (memberMapper.countByEmail(email, memberId) > 0) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }
        if (memberMapper.updateProfile(memberId, name, email) != 1) {
            throw new IllegalStateException("회원 정보 수정에 실패했습니다.");
        }
    }

    /** 현재 비밀번호 확인 후 새 비밀번호를 BCrypt로 다시 암호화한다. */
    @Transactional
    public void changePassword(Long memberId, PasswordChangeForm form) {
        Member member = memberMapper.findById(memberId);
        Member authenticated = member == null ? null : memberMapper.findByLoginId(member.getLoginId());
        if (authenticated == null || !passwordEncoder.matches(form.getCurrentPassword(), authenticated.getPasswordHash())) {
            throw new IllegalArgumentException("현재 비밀번호가 올바르지 않습니다.");
        }
        if (!loginValidator.checkPassword(form.getNewPassword())) {
            throw new IllegalArgumentException("새 비밀번호는 8자 이상, 72바이트 이하로 입력해 주세요.");
        }
        if (!form.getNewPassword().equals(form.getNewPasswordConfirm())) {
            throw new IllegalArgumentException("새 비밀번호 확인이 일치하지 않습니다.");
        }
        if (memberMapper.updatePassword(memberId, passwordEncoder.encode(form.getNewPassword())) != 1) {
            throw new IllegalStateException("비밀번호 변경에 실패했습니다.");
        }
    }
}
