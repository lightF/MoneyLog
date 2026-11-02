package com.work.Service;

import com.work.domain.Work;
import com.work.mapper.WorkMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkService {

    private final WorkMapper workMapper;

    public WorkService(WorkMapper workMapper) {
        this.workMapper = workMapper;
    }

    public String insert(Work work) {
        int result = workMapper.insert(work);
        if (result > 0) {
            return "등록성공";
        } else {
            return "등록 실패";
        }
    }

    public List<Work> list() {
        return workMapper.list();
    }

    public String update(Work work) {
        int result = workMapper.update(work);
        if (result > 0) {
            return "수정 성공";
        } else {
            return "수정 실패";
        }
    }

    public String delete(int work) {
        int result = workMapper.delete(work);
        if (result > 0) {
            return "삭제 성공";
        } else {
            return "삭제 실패";
        }
    }

    public Work detail(int id) {

        return workMapper.detail(id);
    }

    public List<Work> joinlist() {
        return workMapper.joinlist();
    }

    public List<Work> innerlist() {
        return workMapper.innerlist();
    }

    public void register(Work work){

    }

    public void checkDuplicateLoginId(String loginId) {

        int count = workMapper.countByLoginId(loginId);

        if (count > 0) {
            throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
        }
    }



}


