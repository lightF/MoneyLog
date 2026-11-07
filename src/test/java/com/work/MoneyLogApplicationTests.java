package com.work;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** 애플리케이션 설정, Mapper XML, 테스트 DB가 함께 시작되는지 확인한다. */
@SpringBootTest
class MoneyLogApplicationTests {

    @Test
    void contextLoads() {
        // Spring Context 초기화 자체가 검증 대상이다.
    }
}
