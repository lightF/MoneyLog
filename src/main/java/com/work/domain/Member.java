package com.work.domain;

import lombok.Data;

import java.time.LocalDateTime;

/** MEMBERS 테이블과 매핑되는 회원 도메인 객체다. */
@Data
public class Member {
    private Long id;
    private String loginId;
    private String passwordHash;
    private String name;
    private String email;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
