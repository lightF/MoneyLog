package com.work.Service;

import com.work.domain.Work;
import com.work.mapper.WorkMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class WorkService {

    private final WorkMapper workMapper;
    private final LoginValidator loginValidator;
    private final PasswordEncoder passwordEncoder;

    public WorkService(WorkMapper workMapper,
                       LoginValidator loginValidator,
                       PasswordEncoder passwordEncoder) {
        this.workMapper = workMapper;
        this.loginValidator = loginValidator;
        this.passwordEncoder = passwordEncoder;
    }

    public String insert(Work work) {
        int result = workMapper.insert(work);
        if (result > 0) {
            return "등록성공";
        } else {
            return "등록 실패";
        }
    }

    /**
     * Thymeleaf 회원가입 화면에서 호출되는 백엔드 업무 로직.
     * 입력 확인 -> 중복 조회 -> 비밀번호 해싱 -> DB 등록
     */
    @Transactional
    public void signup(String loginId, String password, String passwordConfirm) {
        // 1. 사용자가 입력한 아이디 양끝의 불필요한 공백을 제거한다.
        if (loginId == null || loginId.isBlank()) {
            throw new IllegalArgumentException("아이디를 입력해 주세요.");
        }

        String normalizedLoginId = loginId.trim();
        if (!loginValidator.checkLoginId(normalizedLoginId)) {
            throw new IllegalArgumentException("아이디는 영문, 숫자, 밑줄(_) 5~20자로 입력해 주세요.");
        }
        if (!loginValidator.checkPassword(password)) {
            throw new IllegalArgumentException("비밀번호는 8자 이상, 72바이트 이하로 입력해 주세요.");
        }
        if (!password.equals(passwordConfirm)) {
            throw new IllegalArgumentException("비밀번호 확인이 일치하지 않습니다.");
        }

        // 2. 암호화처럼 비용이 드는 작업 전에 DB에서 중복 아이디를 먼저 확인한다.
        if (workMapper.countByLoginId(normalizedLoginId) > 0) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        // 3. 원문 비밀번호는 절대 DB에 저장하지 않고 BCrypt 해시값만 저장한다.
        Work work = new Work();
        work.setLoginId(normalizedLoginId);
        work.setPassword(passwordEncoder.encode(password));

        try {
            // 4. MyBatis Mapper가 INSERT를 실행하며, 정확히 한 행이 등록돼야 성공이다.
            int inserted = workMapper.insert(work);
            if (inserted != 1) {
                throw new IllegalStateException("회원가입 처리에 실패했습니다.");
            }
        } catch (DataIntegrityViolationException e) {
            // DB UNIQUE 제약조건이 동시 가입 요청을 막은 경우에도 같은 메시지를 반환한다.
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.", e);
        }
    }

    public List<Work> list() {
        return workMapper.list();
    }

    public String update(Work work) {
        int result = workMapper.update(work);
        if (result > 0) {
            return "수정 성공";
        } else {
            return "수정 실패";
        }
    }

    public String delete(int work) {
        int result = workMapper.delete(work);
        if (result > 0) {
            return "삭제 성공";
        } else {
            return "삭제 실패";
        }
    }

    public Work detail(int id) {

        return workMapper.detail(id);
    }

    public List<Work> search(Work work) {
        String loginid = work.getLoginId();
        String list = work.getDeptName();
        if (loginid.length() < 3 || loginid.length() > 10) {
            return new ArrayList<>();
        }
        return workMapper.search(work);

    }

    public List<Work> joinlist() {
        return workMapper.joinlist();
    }

    public List<Work> innerlist() {
        return workMapper.innerlist();
    }
}


