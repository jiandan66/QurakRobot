package com.javaquarkpan.service;

import com.alibaba.fastjson2.JSONObject;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 13:41
 * @Version: 1.0
 **/
public interface WxCallBackService {
    /**
     * 微信机器人回调
     * @param jsonObject
     */
    void wxCallBack(JSONObject jsonObject);

}
