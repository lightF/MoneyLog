package com.work.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI에 표시할 MoneyLog API 기본 정보를 설정한다. */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI moneyLogOpenApi() {
        return new OpenAPI().info(new Info()
                .title("MoneyLog API")
                .version("1.0.0")
                .description("로그인 회원 본인의 가계부 조회 API"));
    }
}
