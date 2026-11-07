package com.work.mapper;

import com.work.domain.Work;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WorkMapper {
    int insert(Work work);
    int countByLoginId(@Param("loginId") String loginId);
    int update(Work work);
    int delete(int id);
    Work detail(int id);
    List<Work> list();
    List<Work> joinlist();
    List<Work> innerlist();
    List<Work> search(Work work);

}
