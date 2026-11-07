package com.work.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Bean으로 등록하면 서비스가 구현 클래스가 아닌 PasswordEncoder 인터페이스에 의존한다.
        // 따라서 테스트가 쉬워지고 향후 다른 암호화 방식으로도 교체할 수 있다.
        return new BCryptPasswordEncoder();
    }
}
