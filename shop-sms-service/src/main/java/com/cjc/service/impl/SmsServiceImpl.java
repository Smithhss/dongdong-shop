package com.cjc.service.impl;

import com.cjc.constants.AppConstants;
import com.cjc.exception.BusinessException;
import com.cjc.service.SmsService;
import com.cjc.util.VerifyCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

@Service
public class SmsServiceImpl implements SmsService {

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void phoneCode(String phone) {

        //key: 业务键:手机号   value: 验证码:时间戳
        String key = String.format(AppConstants.REGISTER_KEY, phone);
        // 非空校验
        if(StringUtils.isEmpty( phone)){
            throw new BusinessException("手机号不能为空");
        }

        String code = "";

        // 1. 从redis中获取验证码
        Object obj = redisTemplate.opsForValue().get(key);
        if(obj!=null){  // 之前发过，没有过期
            // 判断验证码是否超过了一分钟
            String value = obj.toString();
            String time =value.split(":")[1];
            code =value.split(":")[0];
            if(System.currentTimeMillis()-Long.valueOf(time)<1*60*1000){
                throw new BusinessException("一分钟之内不允许重复获取");
            }
            // 重新发送验证码，设置过期时间
        }else{
            //  redis中没有验证码。
            // 生成验证码，存入redis
            code = VerifyCodeUtil.generateCode();
        }

        // 发送短信验证码
        System.out.println("您的验证码为："+code+",请在5分钟之内使用！");

        redisTemplate.opsForValue().set(
                key,  // key
                code+":"+System.currentTimeMillis(),  // value
                5,  // 时间
                TimeUnit.MINUTES  // 单位
        );
    }
}
