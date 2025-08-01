package com.javaquarkpan.exception;


/**
 * 服务异常
 *
 * @author hwk
 */
public class ServiceException extends RuntimeException {
    /**
     * API返回结果状态码枚举
     */
    private ApiResponseCodeEnum codeEnum;

    /**
     * 消息
     */
    private String msg;

    /**
     * 数据
     */
    private Object data;

    /**
     * 是否打印日志
     */
    private Boolean printFlag;

    public ServiceException(String msg) {
        super(msg, null, false, false);
        this.msg = msg;
        this.printFlag = false;
    }

    public ServiceException(ApiResponseCodeEnum codeEnum) {
        super(codeEnum.getMsg(), null, false, false);
        this.codeEnum = codeEnum;
        this.msg = codeEnum.getMsg();
        this.printFlag = false;
    }

    public ServiceException(ApiResponseCodeEnum codeEnum, String msg) {
        super(msg, null, false, false);
        this.codeEnum = codeEnum;
        this.msg = msg;
        this.printFlag = false;
    }

    public ServiceException(ApiResponseCodeEnum codeEnum, Object data, Boolean printFlag) {
        super(codeEnum.getMsg(), null, false, printFlag);
        this.codeEnum = codeEnum;
        this.msg = codeEnum.getMsg();
        this.data = data;
        this.printFlag = printFlag;
    }

    public ServiceException(ApiResponseCodeEnum codeEnum, String msg, Object data, Boolean printFlag) {
        super(msg, null, false, printFlag);
        this.codeEnum = codeEnum;
        this.msg = msg;
        this.data = data;
        this.printFlag = printFlag;
    }

    public ApiResponseCodeEnum getCodeEnum() {
        return codeEnum;
    }

    public void setCodeEnum(ApiResponseCodeEnum codeEnum) {
        this.codeEnum = codeEnum;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Boolean getPrintFlag() {
        return printFlag;
    }

    public void setPrintFlag(Boolean printFlag) {
        this.printFlag = printFlag;
    }
}
