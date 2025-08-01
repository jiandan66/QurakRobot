package com.javaquarkpan.enums;

/**
 * 返回值状态枚举
 *
 * @author huwenkang
 */
public enum HttpStatusEnum {
    /**
     * 状态
     */
    ERR(500, "未知异常"),
    SUCCESS(0, "成功"),
    AUTH(401, "无权限"),
    LOGIN_OUT(-1, "登录状态已失效");
    private Integer code;
    private String msg;

    private HttpStatusEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setValue(String msg) {
        this.msg = msg;
    }
}
