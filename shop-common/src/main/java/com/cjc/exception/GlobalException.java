package com.cjc.exception;


import com.cjc.enums.AppConstantsEnum;
import com.cjc.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // 统一异常处理类
@Slf4j
public class GlobalException {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e){

        return Result.error(e.getCode(),e.getMessage());
    }


    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e){
        e.printStackTrace();
        return Result.error(AppConstantsEnum.NETWORK_ERROR);
    }
}
