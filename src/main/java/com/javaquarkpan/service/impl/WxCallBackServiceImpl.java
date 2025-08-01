package com.javaquarkpan.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.javaquarkpan.service.WxCallBackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 13:43
 * @Version: 1.0
 **/
@Slf4j
@Service
public class WxCallBackServiceImpl implements WxCallBackService {
    @Override
    public void wxCallBack(JSONObject jsonObject) {
        String wxId = jsonObject.getString("wxid");
        JSONObject object = jsonObject.getJSONObject("data").getJSONObject("data");
        JSONArray jsonArray = object.getJSONArray("atWxidList");
        String msg = object.getString("msg");
        Integer msgSource = object.getInteger("msgSource");
        Integer msgType = object.getInteger("msgType");
        String msgId = object.getString("msgId");
        String finalFromWxId = object.getString("finalFromWxid");
        String fromWxId = object.getString("fromWxid");
        if (msgSource != null && msgSource == 1) {
            return;
        }
        if (msgType != 1) {
            return;
        }
        if (StrUtil.isEmpty(msg) || !msg.contains("@")) {
            return;
        }
        if (jsonArray.isEmpty()) {
            return;
        }
        String atWx = jsonArray.get(0).toString();
        if (!atWx.equals(wxId)) {
            return;
        }
    }
}
