package com.javaquarkpan.service;

import com.alibaba.fastjson2.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 13:45
 * @Version: 1.0
 **/

public interface QuarkSearchService {

    /**
     * 趣盘搜
     * 地址：https://pan.funletu.com
     * @param name
     * @return
     */
    List<JSONObject> funletuSearchList(String name);
    /**
     * 短剧
     * 地址：https://qkduanju.com
     * @param name
     * @return
     */
    List<JSONObject> djSearchList(String name);

    /**
     * 创建随机请求头 避免使用Jsoup的时候被封禁
     * @return
     */
    Map<String, String> createRequestHeaders();

    /**
     * 解析网页信息
     * @param headers
     * @param dataList
     */
    void analysisHtml(Map<String, String> headers,List<JSONObject> dataList);
}
