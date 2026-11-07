package com.work.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    /**
     * 회원 비밀번호를 단방향 해시로 변환할 PasswordEncoder를 등록한다.
     * BCrypt 결과에는 매번 다른 salt가 포함되므로 로그인할 때는 문자열을 직접 비교하지 않고
     * passwordEncoder.matches(입력 비밀번호, 저장된 해시)를 사용해야 한다.
     *
     * @return 애플리케이션 전체에서 주입받아 사용할 BCrypt 인코더
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Bean으로 등록하면 서비스가 구현 클래스가 아닌 PasswordEncoder 인터페이스에 의존한다.
        // 따라서 테스트가 쉬워지고 향후 다른 암호화 방식으로도 교체할 수 있다.
        return new BCryptPasswordEncoder();
    }
}
