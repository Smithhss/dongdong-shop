package com.cjc.controller;

import com.alibaba.fastjson.JSONObject;
import com.cjc.dto.LoginDto;
import com.cjc.enums.AppConstantsEnum;
import com.cjc.exception.BusinessException;
import com.cjc.result.Result;
import com.cjc.usernamepasswordtoken.LoginUsernamePasswordToken;
import com.cjc.util.JwtUtil;
import com.cjc.vo.TbOperatorVo;
import com.cjc.vo.TbSellerVo;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.IncorrectCredentialsException;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.subject.Subject;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import static com.cjc.constant.SSOConstants.*;

@RestController
@RequestMapping("/sso")
public class LoginController {


    /**
     * 运营商的登陆接口
     */
    @PostMapping("/operatorLogin")
    public Result OperatorLogin(@RequestBody LoginDto loginDto){
        // 1. 参数校验
        String username = loginDto.getUsername();
        String password = loginDto.getPassword();
        if(StringUtils.isEmpty( username) || StringUtils.isEmpty(password)){
            return Result.error(AppConstantsEnum.USERNAME_PASSWORD_NOT_EMPTY);
        }

        // 2. 封装参数
        LoginUsernamePasswordToken token = new LoginUsernamePasswordToken(username, password,OPERATOR);

        // 3. 登陆
        Subject subject = SecurityUtils.getSubject();

        try {
            subject.login(token);
        } catch (UnknownAccountException e) {
            throw new BusinessException(AppConstantsEnum.USERNAME_NOT_EXIST);
        } catch (IncorrectCredentialsException e) {
            throw new BusinessException(AppConstantsEnum.PASSWORD_ERROR);
        }

        // 生成token
        TbOperatorVo operator = (TbOperatorVo)subject.getPrincipal();
        operator.setPasssword("");
        operator.setSalt("");
        // 令牌
        String jwtToken = JwtUtil.createJwt(operator.getId().toString(), JSONObject.toJSONString(operator), "operatorRole");

        return Result.success(jwtToken);

    }

    /**
     * 商家的登陆接口
     */
    @PostMapping("/sellerLogin")
    public Result sellerLogin(@RequestBody LoginDto loginDto){
        // 1. 参数校验
        String username = loginDto.getUsername();
        String password = loginDto.getPassword();
        if(StringUtils.isEmpty( username) || StringUtils.isEmpty(password)){
            return Result.error(AppConstantsEnum.USERNAME_PASSWORD_NOT_EMPTY);
        }

        // 2. 封装参数
        LoginUsernamePasswordToken token = new LoginUsernamePasswordToken(username, password, SELLER);

        // 3. 登陆
        Subject subject = SecurityUtils.getSubject();

        try {
            subject.login(token);
        } catch (UnknownAccountException e) {
            throw new BusinessException(AppConstantsEnum.USERNAME_NOT_EXIST);
        } catch (IncorrectCredentialsException e) {
            throw new BusinessException(AppConstantsEnum.PASSWORD_ERROR);
        }

        // 生成token
        TbSellerVo seller = (TbSellerVo)subject.getPrincipal();

        TbSellerVo tbSellerVo = new TbSellerVo();
        tbSellerVo.setSellerId(seller.getSellerId());
        tbSellerVo.setName(seller.getName());
        tbSellerVo.setNickName(seller.getNickName());


        // 令牌
        String jwtToken = JwtUtil.createJwt(tbSellerVo.getSellerId(), JSONObject.toJSONString(tbSellerVo), "sellerRole");

        return Result.success(jwtToken);

    }

}
