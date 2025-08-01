package com.javaquarkpan.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.javaquarkpan.service.AsyncService;
import com.javaquarkpan.service.CallBckService;
import com.javaquarkpan.service.QuarkPanService;
import com.javaquarkpan.utils.SensitiveWordFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-30 15:02
 * @Version: 1.0
 **/
@Slf4j
@Service
public class CallBckServiceImpl implements CallBckService {

    @Resource
    private AsyncService asyncService;

    @Value(value = "${config.robotUrl}")
    private String robotUrl;

    @Override
    public void callback(JSONObject jsonObject) {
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
        String[] split = msg.split("@");
        String replaceAll = split[0].replaceAll("\\\\u2005", "");
        if (StrUtil.isEmpty(replaceAll)) {
            replaceAll = split[1].replaceAll("简单\\\\u2005", "");
        }
        SensitiveWordFilter filter = SensitiveWordFilter.getInstance();
        boolean containsSensitiveWord = filter.containsSensitiveWord(replaceAll);
        if (containsSensitiveWord) {
            this.sendRobotMsg(wxId, finalFromWxId, fromWxId, "检测到有敏感词", msgId);
            return;
        }
        if (!replaceAll.startsWith("搜")) {
            this.sendRobotMsg(wxId, finalFromWxId, fromWxId, "格式为搜短剧或搜", msgId);
            return;
        }
        asyncService.quarkPanAsync(replaceAll, jsonObject);
    }


    public void sendRobotMsg(String robotWxId, String finalFromWxid, String wxId, String msg, String msgId) {
        if (StrUtil.isBlank(robotWxId) || StrUtil.isBlank(wxId) || StrUtil.isBlank(msg) || StrUtil.isBlank(finalFromWxid)) {
            log.info("机器人发送消息缺少参数");
            return;
        }
        msg = msg + "\r[@,wxid=" + finalFromWxid + ",nick=,isAuto=true]";
        String url = robotUrl+"/qianxun/httpapi?wxid=" + robotWxId;
        JSONObject reqJson = new JSONObject();
        reqJson.put("type", "Q0001");
        JSONObject dataJson = new JSONObject();
        dataJson.put("wxid", wxId);
        dataJson.put("msg", msg);
        dataJson.put("compatible", 1);
        dataJson.put("msgId", msgId);
        reqJson.put("data", dataJson);
        log.info("机器人发送消息参数：{}", reqJson.toJSONString());
        String post = HttpRequest.post(url)
                .body(reqJson.toJSONString(), "application/json; charset=UTF-8")
                .execute()
                .charset("UTF-8")
                .body();
        log.info("机器人发送消息返回：{}", post);
        JSONObject respJson = JSONObject.parseObject(post);
        Integer code = respJson.getInteger("code");
        if (code == 200) {
            log.info("发送成功");
        } else {
            log.info("发送失败");
        }
    }

}
