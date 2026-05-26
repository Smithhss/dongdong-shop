package com.cjc.result;

import com.cjc.enums.AppConstantsEnum;

public class Result<T> {

    private String code;
    private String message;
    private T data;

    public Result(String code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Result(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public Result() {
    }

    public static <T> Result<T> success(T data) {
        return new Result<T>("200", "success", data);
    }

    public static <T> Result<T> success() {
        return new Result<T>("200", "success");
    }

    public static <T> Result<T> success(AppConstantsEnum appConstantsEnum) {
        return new Result<T>(appConstantsEnum.getCode(), appConstantsEnum.getMessage());
    }

    public static <T> Result<T> error(String code, String message) {
        return new Result<T>(code, message);
    }

    public static <T> Result<T> error(AppConstantsEnum appConstantsEnum) {
        return new Result<T>(appConstantsEnum.getCode(), appConstantsEnum.getMessage());
    }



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

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "Result{" +
                "code='" + code + '\'' +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
