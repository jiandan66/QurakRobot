package com.javaquarkpan.service;

import com.alibaba.fastjson2.JSONObject;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 13:42
 * @Version: 1.0
 **/
public interface AsyncService {

    /**
     *
     * @param name
     */
    void quarkPanAsync(String name, JSONObject jsonObject);
}
