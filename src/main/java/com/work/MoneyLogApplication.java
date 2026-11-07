package com.work;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MoneyLogApplication {

    /**
     * MoneyLog 애플리케이션의 시작점이다.
     * Spring Boot가 com.work 하위의 Controller, Service, Mapper, Config를 찾아 등록한다.
     *
     * @param args 실행 시 전달되는 명령행 인자
     */
    public static void main(String[] args) {
        SpringApplication.run(MoneyLogApplication.class, args);
    }
}
