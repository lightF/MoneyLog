package com.work.controller;

import com.work.Service.WorkService;
import com.work.domain.Work;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class WorkController {

    private final WorkService workService;

    public WorkController(WorkService workService) {
        this.workService = workService;
    }

    //Swagger에서 JSON을 보낼 거니까 @RequestBody
    @PostMapping("/insert")
    public String insert(@RequestBody Work work) {
        return workService.insert(work);
    }

    @GetMapping("/list")
    public List<Work> list(Model model) {
        model.addAttribute("work", workService.list());
        return workService.list();
    }

    @PostMapping("/update")
    public String update(@RequestBody Work work) {

        return workService.update(work);
    }

    @GetMapping("/detail")
    public Work detail(int id) {
        return workService.detail(id);
    }

    @DeleteMapping("/delete")
    public String delete(@RequestParam int id) {
        return workService.delete(id);
    }

    @GetMapping("/joinlist")
    public List<Work> joinlist() {
        return workService.joinlist();
    }

    @GetMapping("/innerlist")
    public List<Work> innerlist() {
        return workService.innerlist();
    }
    @GetMapping("/search")
    public List<Work> search(Work work) {

        return workService.search(work);
    }

}
