package com.work.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SignupMapper {
    int countByLoginId(@Param("loginId") String loginId);

    int countByDeptId(@Param("deptId") Integer deptId);

    int insertMember(
            @Param("loginId") String loginId,
            @Param("passwordHash") String passwordHash,
            @Param("deptId") Integer deptId
    );
}



