package com.work.Service;

import com.work.domain.Work;
import com.work.mapper.SignupMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SignupService {

    private final SignupMapper signupMapper;

    private final PasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public SignupService(SignupMapper signupMapper) {
        this.signupMapper = signupMapper;
    }

    public void register(Work work) {

        String loginId = work.getLoginId();
        String password = work.getPassword();
        Integer deptId = work.getDeptId();

        // 1. 아이디 유효성 검사
        if (loginId == null ||
                !loginId.matches("[a-zA-Z0-9]{5,20}")) {

            throw new IllegalArgumentException(
                    "아이디는 영문/숫자 5~20자로 입력하세요.");
        }

        // 2. 비밀번호 유효성 검사
        if (password == null || password.length() < 8) {

            throw new IllegalArgumentException(
                    "비밀번호는 8자 이상 입력하세요.");
        }

        // 3. 아이디 중복 검사
        int count = signupMapper.countByLoginId(loginId);

        if (count > 0) {
            throw new IllegalArgumentException(
                    "이미 존재하는 아이디입니다.");
        }

        // 4. 부서 존재 여부 검사
        if (deptId == null || deptId <= 0 ||
                signupMapper.countByDeptId(deptId) == 0) {

            throw new IllegalArgumentException(
                    "존재하지 않는 부서 번호입니다.");
        }

        // 5. 비밀번호 해시 처리
        String passwordHash = passwordEncoder.encode(password);

        // 6. 회원 DB 등록
        try {
            int result = signupMapper.insertMember(
                    loginId, passwordHash, deptId);

            if (result != 1) {
                throw new IllegalStateException(
                        "회원 등록에 실패했습니다.");
            }

        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException(
                    "이미 존재하는 아이디입니다.", e);
        }
    }
}