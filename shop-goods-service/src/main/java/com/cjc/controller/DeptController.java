package com.cjc.controller;


import com.cjc.pojo.Dept;
import com.cjc.result.Result;
import com.cjc.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dept")
public class DeptController {

    @Autowired
    private DeptService deptService;

    @GetMapping("/queryAll")
    public Result queryAll(){
        List<Dept> list = deptService.queryAll();
        return Result.success(list);
    }
}
