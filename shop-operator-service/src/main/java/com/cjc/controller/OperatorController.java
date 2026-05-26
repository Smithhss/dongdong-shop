package com.cjc.controller;


import com.cjc.pojo.TbOperator;
import com.cjc.result.Result;
import com.cjc.service.OperatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/operator")
public class OperatorController {

    @Autowired
    private OperatorService operatorService;

    @GetMapping("/queryByUsername")
    public Result<TbOperator> queryByUsername(@RequestParam("username") String username) {
        TbOperator operator = operatorService.queryByUsername(username);
        return Result.success(operator);
    }
}
