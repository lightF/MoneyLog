package com.work;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** 실제 Thymeleaf 렌더링과 로그인 세션을 포함해 모든 주요 화면이 열리는지 검증한다. */
@SpringBootTest
@Transactional
class PageRenderingIntegrationTest {
    @Autowired WebApplicationContext context;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void 회원가입_로그인_후_전체_메뉴_화면을_렌더링한다() throws Exception {
        mockMvc.perform(get("/signup"))
                .andExpect(status().isOk()).andExpect(view().name("signup"));

        mockMvc.perform(post("/signup")
                        .param("loginId", "screen01")
                        .param("name", "화면 테스트")
                        .param("email", "screen01@example.com")
                        .param("password", "password123")
                        .param("passwordConfirm", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=1"));

        HttpSession session = mockMvc.perform(post("/login")
                        .param("loginId", "screen01")
                        .param("password", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn().getRequest().getSession(false);
        MockHttpSession mockSession = (MockHttpSession) session;

        assertPage("/dashboard", "dashboard", mockSession);
        assertPage("/incomes", "incomes/list", mockSession);
        assertPage("/incomes/new", "incomes/form", mockSession);
        assertPage("/expenses", "expenses/list", mockSession);
        assertPage("/expenses/new", "expenses/form", mockSession);
        assertPage("/categories", "categories/list", mockSession);
        assertPage("/budgets", "budgets/index", mockSession);
        assertPage("/statistics", "statistics/index", mockSession);
        assertPage("/mypage", "mypage/index", mockSession);
    }

    @Test
    void 비로그인_사용자는_보호화면에서_로그인으로_이동한다() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?required=1"));
    }

    private void assertPage(String url, String viewName, MockHttpSession session) throws Exception {
        mockMvc.perform(get(url).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name(viewName));
    }
}
