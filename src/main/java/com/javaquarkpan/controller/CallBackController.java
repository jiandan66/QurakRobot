package com.javaquarkpan.controller;

import com.alibaba.fastjson2.JSONObject;
import com.javaquarkpan.service.CallBckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-30 13:39
 * @Version: 1.0
 **/
@Slf4j
@RequestMapping("/callback")
@RestController
public class CallBackController {

    @Resource
    private CallBckService callBckService;

    @PostMapping("/wx")
    public String wx(@RequestBody JSONObject jsonObject) {
        log.info("微信回调：{}",jsonObject);
        callBckService.callback(jsonObject);
        return "success";
    }
}
