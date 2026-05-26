package com.cjc.controller;


import com.alibaba.fastjson.JSONObject;
import com.cjc.dto.UserRegisterDto;
import com.cjc.enums.AppConstantsEnum;
import com.cjc.pojo.TbUser;
import com.cjc.result.Result;
import com.cjc.service.UserService;
import com.cjc.util.JwtUtil;
import com.cjc.vo.TbUserVo;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.IncorrectCredentialsException;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result register(@RequestBody UserRegisterDto userRegisterDto){
        userService.register(userRegisterDto);

        return Result.success();
    }

    @PostMapping("/login")
    public Result login(@RequestBody Map<String,String> map){
        String username = map.get("username");
        String password = map.get("password");

        // 1. 非空判断
        if(StringUtils.isEmpty(username) || StringUtils.isEmpty(password)){
            return Result.error(AppConstantsEnum.USERNAME_PASSWORD_NOT_EMPTY);
        }

        // 2. 封装参数
        UsernamePasswordToken token = new UsernamePasswordToken(username, password);

        // 3. subject
        Subject subject = SecurityUtils.getSubject();
        try {
            subject.login(token);
        } catch (UnknownAccountException e) {
            return Result.error(AppConstantsEnum.USERNAME_NOT_EXIST);
        } catch (IncorrectCredentialsException e) {
            return Result.error(AppConstantsEnum.PASSWORD_ERROR);
        }

        TbUserVo user = (TbUserVo)subject.getPrincipal();
        user.setPassword("");
        user.setSalt("");

        // 返回给前端一个token
        String jwtToken = JwtUtil.createJwt(user.getId().toString(), JSONObject.toJSONString(user), "userRoles");

        return Result.success(jwtToken);
    }
}
