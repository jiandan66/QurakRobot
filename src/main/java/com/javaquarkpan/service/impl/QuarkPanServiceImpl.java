package com.javaquarkpan.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSONObject;
import com.javaquarkpan.enums.TaskTypeEnum;
import com.javaquarkpan.exception.ServiceException;
import com.javaquarkpan.service.QuarkPanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 09:42
 * @Version: 1.0
 **/
@Slf4j
@Service
public class QuarkPanServiceImpl implements QuarkPanService {

    @Value(value = "${config.pushPlusToken}")
    private String pushPlusToken;


    @Override
    public String getQuarkPanShareDetailToken(String cookies, String pwdId) {
        String url = "https://drive-h.quark.cn/1/clouddrive/share/sharepage/token?" +
                "pr=ucpro&fr=pc&uc_param_str=&__dt=666&__t=" + System.currentTimeMillis();
        JSONObject getTokenBody = new JSONObject();
        getTokenBody.put("pass_code", "");
        getTokenBody.put("pwd_id", pwdId);
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createPost(url)
                    .addHeaders(this.getHeader(cookies))
                    .body(getTokenBody.toJSONString()).execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("获取分享文件token失败", e);
            throw new ServiceException("获取分享文件token失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("获取分享文件token失败：{}", respJson);
            throw new ServiceException("获取分享文件token失败" + respJson);
        }
        return respJson.getJSONObject("data").getString("stoken");
    }

    @Override
    public JSONObject getShareDetail(String cookies, String pwdId, String token) {
        String url = "https://drive-h.quark.cn/1/clouddrive/share/sharepage/detail" +
                "?pr=ucpro&fr=pc&uc_param_str=&pwd_id=" + pwdId +
                "&stoken=" + token + "&pdir_fid=0&force=0&_page=1&_size=50&_fetch_banner=1&_fetch_share=1&_fetch_total=1" +
                "&_sort=file_type:asc,updated_at:desc&__dt=666&__t=" + System.currentTimeMillis();
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createGet(url)
                    .addHeaders(this.getHeader(cookies))
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("获取分享文件详情失败", e);
            throw new ServiceException("获取分享文件详情失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("获取分享文件详情失败：{}", respJson);
            throw new ServiceException("获取分享文件详情失败" + respJson);
        }
        return respJson.getJSONObject("data").getJSONArray("list").getJSONObject(0);
    }

    @Override
    public String createQuarkFile(String cookies, String name, String fileId) {
        if (StrUtil.isEmpty(name)) {
            name = DateUtil.format(new Date(), DatePattern.CHINESE_DATE_PATTERN);
        }
        List<JSONObject> quarkFileList = this.getQuarkFileList(cookies, fileId, null, null);
        String finalName = name;
        //检查是否存在匹配的文件名
        boolean fileExists = quarkFileList.stream()
                .anyMatch(quarkFile -> quarkFile.getString("file_name").equals(finalName));
        JSONObject respJson = null;
        if (fileExists) {
            // 如果文件名存在，返回第一个匹配的文件ID 没有找到，返回null
            String finalName1 = name;
            return quarkFileList.stream()
                    .filter(quarkFile -> quarkFile.getString("file_name").equals(finalName1))
                    .findFirst()
                    .map(quarkFile -> quarkFile.getString("fid"))
                    .orElse(null);
        } else {
            String url = "https://drive-pc.quark.cn/1/clouddrive/file?pr=ucpro&fr=pc&uc_param_str=";
            JSONObject reqJson = new JSONObject();
            reqJson.put("dir_init_lock", false);
            reqJson.put("dir_path", "");
            reqJson.put("file_name", name);
            reqJson.put("pdir_fid", fileId);
            try {
                String body = HttpUtil.createPost(url)
                        .addHeaders(this.getHeader(cookies))
                        .body(reqJson.toJSONString())
                        .execute().body();
                respJson = JSONObject.parse(body);
            } catch (Exception e) {
                log.error("创建文件夹失败", e);
                throw new ServiceException("创建文件夹失败");
            }
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("创建文件夹失败：{}", respJson);
            throw new ServiceException("创建文件夹失败" + respJson);
        }
        return respJson.getJSONObject("data").getString("fid");
    }

    @Override
    public String deleteQuarkFile(String cookies, String fileId) {
        ArrayList<String> arrayList = new ArrayList<>();
        List<JSONObject> quarkFileList = this.getQuarkFileList(cookies, fileId, null, null);
        //过滤引流信息
        for (JSONObject jsonObject : quarkFileList) {
            String formatType = jsonObject.getString("format_type");
            if ("image/png".equals(formatType)) {
                String fileName = jsonObject.getString("file_name");
                String fid = jsonObject.getString("fid");
                fileName = fileName.toUpperCase();
                if (fileName.contains("微信") || fileName.contains("VX") || fileName.contains("WX") || fileName.contains("微信号") ||
                        fileName.contains("群") || fileName.contains("裙") || fileName.contains("WEIXIN")) {
                    arrayList.add(fid);
                }
            }
        }

        if (arrayList.isEmpty()) {
            return null;
        }
        String url = "https://drive-pc.quark.cn/1/clouddrive/file/delete?pr=ucpro&fr=pc&uc_param_str=";
        JSONObject reqJson = new JSONObject();
        reqJson.put("filelist", arrayList);
        reqJson.put("action_type", 2);

        log.info("请求参数：{}", reqJson);
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createPost(url)
                    .addHeaders(this.getHeader(cookies))
                    .body(reqJson.toJSONString())
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("删除文件失败", e);
            throw new ServiceException("删除文件失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("删除文件失败：{}", respJson);
            throw new ServiceException("删除文件失败" + respJson);
        }
        return respJson.getJSONObject("data").getString("task_id");

    }

    @Override
    public List<JSONObject> getQuarkFileList(String cookies, String fileId, Integer page, Integer size) {
        if (page == null) {
            page = 1;
        }
        if (size == null) {
            size = 100;
        }
        String url = "https://drive-pc.quark.cn/1/clouddrive/file/sort?pr=ucpro&fr=pc&uc_param_str=&pdir_fid=" + fileId +
                "&_page=" + page + "&_size=" + size + "&_fetch_total=1&_fetch_sub_dirs=0&_sort=file_type:asc,updated_at:desc";
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createGet(url)
                    .addHeaders(this.getHeader(cookies))
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("获取所有文件详情失败", e);
            throw new ServiceException("获取所有文件详情失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("获取所有文件详情失败：{}", respJson);
            throw new ServiceException("获取所有文件详情失败" + respJson);
        }
        return respJson.getJSONObject("data").getJSONArray("list").toList(JSONObject.class);
    }

    @Override
    public String quarkPanUpload(String cookies, String pwdId, String filePath, String token, List<String> fidList, List<String> fidTokenList) {
        String url = "https://drive-pc.quark.cn/1/clouddrive/share/sharepage/save?pr=ucpro&fr=pc&uc_param_str=&__dt=3401513&__t=" + System.currentTimeMillis();
        JSONObject reqJson = new JSONObject();
        reqJson.put("fid_list", fidList);
        reqJson.put("fid_token_list", fidTokenList);
        reqJson.put("pdir_fid", 0);
        reqJson.put("pdir_save_all", true);
        reqJson.put("scene", "link");
        reqJson.put("pwd_id", pwdId);
        reqJson.put("stoken", URLDecoder.decode(token, CharsetUtil.CHARSET_UTF_8));
        reqJson.put("to_pdir_fid", filePath);
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createPost(url)
                    .addHeaders(this.getHeader(cookies))
                    .body(reqJson.toJSONString())
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("预转存文件失败", e);
            throw new ServiceException("预转存文件失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("预转存文件失败：{}", respJson);
            throw new ServiceException("预转存文件失败" + respJson);
        }
        return respJson.getJSONObject("data").getString("task_id");
    }

    @Override
    public List<String> checkQuarkPanUpload(String cookies, String taskId, Integer type) {
        List<String> arrayList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            try {
                Thread.sleep(100);
            } catch (Exception e) {
                log.error("暂停失败", e);
            }
            String url = "https://drive-pc.quark.cn/1/clouddrive/task?pr=ucpro&fr=pc&uc_param_str=" +
                    "&task_id=" + taskId + "&retry_index=" + i + "&__dt=3402296&__t=" + System.currentTimeMillis();
            JSONObject respJson = null;
            try {
                String body = HttpUtil.createGet(url)
                        .addHeaders(this.getHeader(cookies))
                        .execute().body();
                respJson = JSONObject.parse(body);
            } catch (Exception e) {
                log.error("转存文件失败", e);
                throw new ServiceException("转存文件失败");
            }
            Integer code = respJson.getInteger("code");
            if (code != 0) {
                log.error("转存文件失败：{}", respJson);
                throw new ServiceException("转存文件失败" + respJson);
            }
            JSONObject jsonObject = respJson.getJSONObject("data");
            if (type == TaskTypeEnum.Share.getValue()) {
                //获取分享id
                String shareId = jsonObject.getString("share_id");
                if (shareId != null) {
                    arrayList.add(shareId);
                    break;
                }
            } else if (type == TaskTypeEnum.Save.getValue()) {
                JSONObject saveAsJson = jsonObject.getJSONObject("save_as");
                if (saveAsJson != null) {
                    arrayList = saveAsJson.getList("save_as_top_fids", String.class);
                    if (arrayList != null && !arrayList.isEmpty()) {
                        break;
                    }
                }
            } else if (type == TaskTypeEnum.Del.getValue()) {
                Integer status = jsonObject.getInteger("status");
                if (status != null && status == 2) {
                    break;
                }
            }
        }
        return arrayList;
    }

    @Override
    public String createShare(String cookies, List<String> fidList, String title) {
        String url = "https://drive-pc.quark.cn/1/clouddrive/share?pr=ucpro&fr=pc&uc_param_str=";
        JSONObject reqJson = new JSONObject();
        reqJson.put("fid_list", fidList);
        reqJson.put("title", title);
        reqJson.put("url_type", 1);
        reqJson.put("expired_type", 1);
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createPost(url)
                    .addHeaders(this.getHeader(cookies))
                    .body(reqJson.toJSONString())
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("分享文件失败", e);
            throw new ServiceException("分享文件失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("分享文件失败：{}", respJson);
            throw new ServiceException("分享文件失败" + respJson);
        }
        return respJson.getJSONObject("data").getString("task_id");
    }

    @Override
    public JSONObject getShareUrl(String cookies, String shareId) {
        String url = "https://drive-pc.quark.cn/1/clouddrive/share/password?pr=ucpro&fr=pc&uc_param_str=";
        JSONObject reqJson = new JSONObject();
        reqJson.put("share_id", shareId);
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createPost(url)
                    .addHeaders(this.getHeader(cookies))
                    .body(reqJson.toJSONString())
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("获取分享url失败", e);
            throw new ServiceException("获取分享url失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("获取分享url失败：{}", respJson);
            throw new ServiceException("获取分享url失败" + respJson);
        }
        return respJson.getJSONObject("data");
    }

    @Override
    public List<JSONObject> getShareList(String cookies, String name) {
        name = name.replaceAll("搜", "");
        name = name.replaceAll("短剧", "");
        if(StrUtil.isEmpty(name)){
            return new ArrayList<>();
        }
        String url = "https://drive-pc.quark.cn/1/clouddrive/share/mypage/detail?pr=ucpro&fr=pc&uc_param_str=&_page=1&_size=50&_order_field=created_at&_order_type=desc&_fetch_total=1&_fetch_notify_follow=1";
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createGet(url)
                    .addHeaders(this.getHeader(cookies))
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("获取分享列表失败", e);
            throw new ServiceException("获取分享列表失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 0) {
            log.error("获取分享列表失败：{}", respJson);
            throw new ServiceException("获取分享列表失败" + respJson);
        }

        List<JSONObject> list = respJson.getJSONObject("data").getJSONArray("list").toList(JSONObject.class);

        // 使用Stream实现过滤和转换
        String finalName = name;
        return list.stream()
                .filter(jsonObject -> {
                    // 过滤状态为1的记录
                    Integer status = jsonObject.getInteger("status");
                    return status != null && status == 1;
                })
                .filter(jsonObject -> {
                    // 过滤包含指定名称的记录
                    String title = jsonObject.getString("title");
                    return title != null && title.contains(finalName);
                })
                .map(jsonObject -> {
                    // 转换为需要的格式
                    JSONObject shareJson = new JSONObject();
                    shareJson.put("title", jsonObject.getString("title"));
                    shareJson.put("share_url", jsonObject.getString("share_url"));
                    return shareJson;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void pushWxMsg() {
        String url = "http://www.pushplus.plus/send";
        JSONObject reqJson = new JSONObject();
        reqJson.put("token", pushPlusToken);
        reqJson.put("title", "夸克COOKIES到期提醒");
        reqJson.put("content", "您的夸克COOKIES已到期，请及时更换");
        reqJson.put("template", "html");
        reqJson.put("topic", "");
        JSONObject respJson = null;
        try {
            String body = HttpUtil.createPost(url)
                    .body(reqJson.toJSONString())
                    .execute().body();
            respJson = JSONObject.parse(body);
        } catch (Exception e) {
            log.error("push推送失败", e);
            throw new ServiceException("push推送失败");
        }
        Integer code = respJson.getInteger("code");
        if (code != 200) {
            log.error("push推送失败：{}", respJson);
            throw new ServiceException("push推送失败" + respJson);
        }
    }

    @Override
    public Map<String, String> getHeader(String cookies) {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Cookie", cookies);
        headers.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36");
        return headers;
    }
}
