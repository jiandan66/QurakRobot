package com.javaquarkpan.response;


import com.javaquarkpan.enums.HttpStatusEnum;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 封装返回
 * @Author: hwk
 * @Date: 2024-07-01 16:48
 * @Version: 1.0
 **/
public class RestResponse extends HashMap<String, Object> {
    public RestResponse() {
        put("code", HttpStatusEnum.SUCCESS.getCode());
        put("msg", HttpStatusEnum.SUCCESS.getMsg());
    }

    public static RestResponse error() {
        return error(HttpStatusEnum.ERR.getCode(), HttpStatusEnum.ERR.getMsg());
    }

    public static RestResponse error(String msg) {
        return error(HttpStatusEnum.ERR.getCode(), msg);
    }

    public static RestResponse error(int code, String msg) {
        RestResponse r = new RestResponse();
        r.put("code", code);
        r.put("msg", msg);
        return r;
    }

    public static RestResponse success(String msg) {
        RestResponse r = new RestResponse();
        r.put("msg", msg);
        return r;
    }

    public static RestResponse success(Map<String, Object> map) {
        RestResponse r = new RestResponse();
        r.putAll(map);
        return r;
    }

    public static RestResponse success(Object o) {
        RestResponse r = new RestResponse();
        r.put("msg", "成功");
        r.put("data", o);
        return r;
    }

    public static RestResponse success() {
        return new RestResponse();
    }

    @Override
    public RestResponse put(String key, Object value) {
        super.put(key, value);
        return this;
    }

    public RestResponse put(Object value) {
        super.put("data", value);
        return this;
    }
}
