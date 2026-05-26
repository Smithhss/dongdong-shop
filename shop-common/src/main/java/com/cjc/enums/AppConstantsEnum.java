package com.cjc.enums;

public enum AppConstantsEnum {

    // 错误码 -1001 提示信息：网络异常，稍后重试
    NETWORK_ERROR("-1001", "网络异常，稍后重试"),
    // 错误码 -1002 提示信息：参数错误
    PARAM_ERROR("-1002", "参数错误"),

    // 用户名或密码不能为空
    USERNAME_PASSWORD_NOT_EMPTY("-1003","用户名或密码不能为空"),

    // 用户不存在
    USERNAME_NOT_EXIST("-1004","用户不存在"),

    // 密码错误
    PASSWORD_ERROR("-1005","密码错误"),

    // 认证过期
    AUTHENTICATION_EXPIRED("-1006","认证过期"),

    // 两次密码输入不一致
    PASSWORD_NOT_EQUALS("-1007","两次密码输入不一致"),

    // 用户名已存在
    USERNAME_EXIST("-1008","用户名已存在"),

    // 文件上传失败
    FILE_UPLOAD_FAILED("-1009","文件上传失败"),

    // "200","短信验证码已发送，请在5分钟之内使用"
    SMS_CODE_SENT("200","短信验证码已发送，请在5分钟之内使用");



    AppConstantsEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    private String code;
    private String message;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
