package com.javaquarkpan.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.javaquarkpan.service.QuarkSearchService;
import com.javaquarkpan.utils.RandomIpUtils;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 13:48
 * @Version: 1.0
 **/
@Slf4j
@Service
public class QuarkSearchServiceImpl implements QuarkSearchService {
    @Override
    public List<JSONObject> funletuSearchList(String name) {
        List<JSONObject> list = new ArrayList<>();
        String url = "https://v.funletu.com/search";

        JSONObject queryJson = new JSONObject();
        queryJson.put("searchtext", name);

        JSONObject pageJson = new JSONObject();
        pageJson.put("pageIndex", 1);
        pageJson.put("pageSize", 10);

        JSONObject orderJson = new JSONObject();
        pageJson.put("prop", "sort");
        pageJson.put("order", "desc");
        JSONObject reqJson = new JSONObject();
        reqJson.put("style", "get");
        reqJson.put("datasrc", "search");
        reqJson.put("message", "请求资源列表数据");
        reqJson.put("query", queryJson);
        reqJson.put("order", orderJson);
        reqJson.put("page", pageJson);
        JSONObject respJson = null;
        try {
            String post = HttpUtil.post(url, reqJson.toJSONString());
            log.info("请求结果：{}", post);
            respJson = JSONObject.parseObject(post);
        } catch (Exception e) {
            log.error("请求异常", e);
        }
        if (respJson == null) {
            return null;
        }
        Integer total = respJson.getInteger("total");
        if (total == null || total <= 0) {
            return list;
        }
        JSONArray jsonArray = respJson.getJSONArray("data");
        if (jsonArray.isEmpty()) {
            return list;
        }
        jsonArray.stream()
                .map(item -> (JSONObject) item)
                .forEach(item -> {
                    String link = item.getString("link");
                    if (StrUtil.isEmpty(link)) {
                        link = item.getString("url");
                    }
                    if (!StrUtil.isEmpty(link)) {
                        String searchText = item.getString("searchtext");
                        JSONObject json = new JSONObject();
                        json.put("title", searchText);
                        json.put("url", link);
                        list.add(json);
                    }
                });
        return list;
    }

    @Override
    public List<JSONObject> djSearchList(String name) {
        ArrayList<JSONObject> arrayList = new ArrayList<>();
        String url = "https://qkduanju.com/search/" + name + ".html";
        Map<String, String> requestHeaders = this.createRequestHeaders();
        try {
            Document doc = Jsoup.connect(url).timeout(5000).headers(requestHeaders).get();
            Elements itemTCods = doc.getElementsByClass("item tcod");
            for (Element itemTCod : itemTCods) {
                Element child = Objects.requireNonNull(itemTCod.getElementsByTag("h2").first()).child(0);
                String title = child.text().replaceAll("短剧 ", "");
                Element linkElement = child.select("a.main").first();
                String href = linkElement != null ? linkElement.attr("href") : "";
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("title", title);
                jsonObject.put("href", href);
                arrayList.add(jsonObject);
            }
            this.analysisHtml(requestHeaders, arrayList);
        } catch (Exception e) {
            log.error("网页解析异常", e);
        }
        return arrayList;
    }

    @Override
    public Map<String, String> createRequestHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36");
        // 添加随机IP头
        String randomIp = RandomIpUtils.getRandomIp();
        headers.put("x-forwarded-for", randomIp);
        headers.put("Proxy-Client-IP", randomIp);
        headers.put("X-Forwarded-For", randomIp);
        headers.put("WL-Proxy-Client-IP", randomIp);
        headers.put("X-Real-IP", randomIp);
        return headers;
    }

    @Override
    public void analysisHtml(Map<String, String> headers, List<JSONObject> dataList) {
        if (dataList.isEmpty()) {
            return;
        }
        for (JSONObject item : dataList) {
            try {
                // 添加请求间隔，避免频繁请求
                Thread.sleep(1000);
                String url = item.getString("href");
                Document doc = Jsoup.connect(url)
                        .timeout(5000)
                        .headers(headers)
                        .get();
                Elements links = doc.select("a.download-button[href*=quark]");
                if (!links.isEmpty()) {
                    item.put("url", Objects.requireNonNull(links.first()).attr("href"));
                }
            } catch (InterruptedException e) {
                log.warn("请求间隔被中断", e);
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("抓取详情页失败: {}", item.getString("href"), e);
            }
        }
    }
}

