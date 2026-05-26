package com.cjc.exception;

import com.cjc.enums.AppConstantsEnum;

public class BusinessException extends RuntimeException{

    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public BusinessException(String message, String code) {
        super(message);
        this.code = code;
    }

    public BusinessException(AppConstantsEnum appConstantsEnum) {
        super(appConstantsEnum.getMessage());
        this.code = appConstantsEnum.getCode();
    }

    public BusinessException(String message) {
        super(message);
    }
}
