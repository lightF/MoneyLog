package com.work.domain;

import lombok.Data;

@Data
public class Work {
    private int id;
    private String loginId;
    private String password;
    // 기존 원격 코드의 부서 회원가입 기능과 호환하기 위한 부서 식별자
    private Integer deptId;
    private String deptName;
}
