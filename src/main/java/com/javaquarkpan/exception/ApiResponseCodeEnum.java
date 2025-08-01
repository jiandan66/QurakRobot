package com.javaquarkpan.exception;


/**
 * API返回结果状态码枚举
 * @author huwenkang
 */
public enum ApiResponseCodeEnum {
    SUCCESS(0, "成功"),
    FAIL(500, "失败"),
    LOGIN_OUT(-1, "登录状态已失效"),
    EXP_CODE(101, "验证码已失效");

    private final Integer code;
    private final String msg;

    ApiResponseCodeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
