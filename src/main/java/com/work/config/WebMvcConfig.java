package com.work.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 인증이 필요한 URL 범위를 명시한다. 정적 파일과 인증·Swagger URL은 제외한다. */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private final LoginInterceptor loginInterceptor;

    public WebMvcConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/dashboard/**", "/incomes/**", "/expenses/**", "/categories/**",
                        "/budgets/**", "/statistics/**", "/mypage/**", "/logout", "/api/**");
    }
}
