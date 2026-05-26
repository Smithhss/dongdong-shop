package com.cjc.controller;

import com.cjc.result.Result;
import com.cjc.service.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.cjc.enums.AppConstantsEnum.SMS_CODE_SENT;

@RestController
@RequestMapping("/sms")
public class SmsController {

    @Autowired
    private SmsService smsService;

    @GetMapping("/phoneCode/{phone}")
    public Result phoneCode(@PathVariable("phone") String phone){
        smsService.phoneCode(phone);
        return Result.success(SMS_CODE_SENT);
    }
}
