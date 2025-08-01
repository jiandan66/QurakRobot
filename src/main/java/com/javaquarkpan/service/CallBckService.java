package com.javaquarkpan.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.Map;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-30 15:00
 * @Version: 1.0
 **/
public interface CallBckService {

    /**
     * 微信机器人回调
     *
     * @param jsonObject
     */
    void callback(JSONObject jsonObject);
}
