package com.work.controller;

import com.work.Service.WorkService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final WorkService workService;

    public LoginController(WorkService workService) {
        this.workService = workService;
    }
    @GetMapping("/login")
    public String loginPage(){
        return "login";
    }
}
