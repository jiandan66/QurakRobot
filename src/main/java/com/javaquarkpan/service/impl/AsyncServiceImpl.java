package com.javaquarkpan.service.impl;

import cn.hutool.core.net.URLEncodeUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.javaquarkpan.enums.TaskTypeEnum;
import com.javaquarkpan.exception.ServiceException;
import com.javaquarkpan.service.AsyncService;
import com.javaquarkpan.service.QuarkPanService;
import com.javaquarkpan.service.QuarkSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 18:06
 * @Version: 1.0
 **/
@Slf4j
@Service
public class AsyncServiceImpl implements AsyncService {

    @Resource
    private QuarkPanService quarkPanService;

    @Resource
    private QuarkSearchService quarkSearchService;

    @Value(value = "${config.quarkCookie}")
    private String cookies;

    @Value(value = "${config.robotUrl}")
    private String robotUrl;

    @Value(value = "${config.quarkFileId}")
    private String quarkFileId;


    @Async("firstExecutor")
    @Override
    public void quarkPanAsync(String name, JSONObject json) {
        try {
            String prefix = ">>>>>>>>>>>>>搜索结果<<<<<<<<<<<<";
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(prefix).append("\r");
            String wxId = json.getString("wxid");
            JSONObject object = json.getJSONObject("data").getJSONObject("data");
            String msgId = object.getString("msgId");
            String finalFromWxId = object.getString("finalFromWxid");
            String fromWxId = object.getString("fromWxid");
            List<JSONObject> shareList = quarkPanService.getShareList(cookies, name);
            if (!shareList.isEmpty()) {
                for (JSONObject jsonObject : shareList) {
                    String title1 = jsonObject.getString("title");
                    String shareUrl = jsonObject.getString("share_url");
                    stringBuilder.append(title1).append("\r").append(shareUrl).append("\r");
                }
                this.sendRobotMsg(wxId, finalFromWxId, fromWxId, stringBuilder.toString(), msgId);
                return;
            }
            List<JSONObject> jsonObjectList = new ArrayList<>();
            if (name.startsWith("搜短剧")) {
                jsonObjectList = quarkSearchService.djSearchList(name.replaceAll("搜短剧", ""));
            } else if (name.startsWith("搜")) {
                jsonObjectList = quarkSearchService.funletuSearchList(name.replaceAll("搜", ""));
            }
            if (jsonObjectList.isEmpty()) {
                this.sendRobotMsg(wxId, finalFromWxId, fromWxId, "未搜索到数据", msgId);
                return;
            }
            for (JSONObject jsonObject : jsonObjectList) {
                try {
                    String url = jsonObject.getString("url");
                    String title = jsonObject.getString("title");
                    List<JSONObject> shareUrlList = quarkPanService.getShareList(cookies, title);
                    if (!shareUrlList.isEmpty()) {
                        for (JSONObject shareUrl : shareUrlList) {
                            String shareTitle = shareUrl.getString("title");
                            if (shareTitle.equals(title)) {
                                stringBuilder.append(title).append("\r").append(shareUrl.getString("share_url")).append("\r");
                                break;
                            }
                        }
                        continue;
                    }
                    String pwdId = url.substring(url.lastIndexOf("/") + 1);
                    //获取文件token
                    String token = URLEncodeUtil.encodeAll(quarkPanService.getQuarkPanShareDetailToken(cookies, pwdId), CharsetUtil.CHARSET_UTF_8);
                    //获取文件详情
                    JSONObject shareDetail = quarkPanService.getShareDetail(cookies, pwdId, token);
                    String fid = shareDetail.getString("fid");
                    String shareFidToken = shareDetail.getString("share_fid_token");
                    ArrayList<String> arrayList = new ArrayList<>();
                    arrayList.add(fid);
                    ArrayList<String> shareFidTokenList = new ArrayList<>();
                    shareFidTokenList.add(shareFidToken);
                    //创建or获取文件夹id
                    String quarkFile = quarkPanService.createQuarkFile(cookies, null, quarkFileId);
                    //转存
                    String uploadTaskId = quarkPanService.quarkPanUpload(cookies, pwdId, quarkFile, token, arrayList, shareFidTokenList);
                    //获取转存结果和转存文件id
                    List<String> panUploadFileIdList = quarkPanService.checkQuarkPanUpload(cookies, uploadTaskId, TaskTypeEnum.Save.getValue());
                    if (panUploadFileIdList.isEmpty()) {
                        continue;
                    }
                    //创建分享
                    String shareTaskId = quarkPanService.createShare(cookies, panUploadFileIdList, title);
                    //获取分享结果和分享id
                    List<String> shareIdList = quarkPanService.checkQuarkPanUpload(cookies, shareTaskId, TaskTypeEnum.Share.getValue());
                    if (shareIdList.isEmpty()) {
                        continue;
                    }
                    for (String s : shareIdList) {
                        JSONObject shareJson = quarkPanService.getShareUrl(cookies, s);
                        String title1 = shareJson.getString("title");
                        String shareUrl = shareJson.getString("share_url");
                        stringBuilder.append(title1).append("\r").append(shareUrl).append("\r");
                    }
                } catch (ServiceException exception) {
                    String msg = exception.getMsg();
                    if (msg.contains("401")) {
                        quarkPanService.pushWxMsg();
                    }
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }
            this.sendRobotMsg(wxId, finalFromWxId, fromWxId, stringBuilder.toString(), msgId);
        } catch (ServiceException serviceException) {
            String msg = serviceException.getMsg();
            if (msg.contains("401")) {
                quarkPanService.pushWxMsg();
            }
        }

    }

    public void sendRobotMsg(String robotWxId, String finalFromWxid, String wxId, String msg, String msgId) {
        if (StrUtil.isBlank(robotWxId) || StrUtil.isBlank(wxId) || StrUtil.isBlank(msg) || StrUtil.isBlank(finalFromWxid)) {
            log.info("机器人发送消息缺少参数");
            return;
        }
        msg = msg + "\r[@,wxid=" + finalFromWxid + ",nick=,isAuto=true]";
        String url = robotUrl + "/qianxun/httpapi?wxid=" + robotWxId;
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
