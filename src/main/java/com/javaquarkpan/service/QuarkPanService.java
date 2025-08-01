package com.javaquarkpan.service;

import com.alibaba.fastjson2.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: hwk
 * @Date: 2025-07-31 09:34
 * @Version: 1.0
 **/
public interface QuarkPanService {

    /**
     * 获取分享的资源stoken
     *
     * @param cookies cookies
     * @param pwdId   分享id
     * @return
     */
    String getQuarkPanShareDetailToken(String cookies, String pwdId);

    /**
     * 获取分享文件夹详情
     *
     * @param cookies cookies
     * @param pwdId   分享id
     * @param token   token
     * @return
     */
    JSONObject getShareDetail(String cookies, String pwdId, String token);

    /**
     * 创建夸克文件夹or获取已存在文件夹id
     *
     * @param cookies cookies
     * @param name    文件夹名称
     * @param fileId  父级文件夹id
     * @return
     */
    String createQuarkFile(String cookies, String name, String fileId);

    /**
     * 删除指定文件
     * @param cookies
     * @param fileId
     */
    String deleteQuarkFile(String cookies,  String fileId);

    /**
     * 获取指定文件夹下面的文件夹 （如果需要可以递归遍历所有文件夹）
     *
     * @param cookies
     * @param fileId  父级文件夹id 主目录为（0）
     * @param page    页码
     * @param size    数量
     * @return
     */
    List<JSONObject> getQuarkFileList(String cookies, String fileId, Integer page, Integer size);

    /**
     * 执行转存
     *
     * @param cookies
     * @param pwdId
     * @param filePath
     * @param token
     * @return
     */
    String quarkPanUpload(String cookies, String pwdId, String filePath, String token,List<String> fidList,List<String> fidTokenList);

    /**
     * 校验转存是否成功
     *
     * @param cookies cookies
     * @param taskId  任务id
     * @param type    类型 0分享 1转存
     */
    List<String> checkQuarkPanUpload(String cookies, String taskId, Integer type);

    /**
     * 根据文件id列表创建分享列表
     *
     * @param cookies
     * @param fidList
     * @param title
     * @return
     */
    String createShare(String cookies, List<String> fidList, String title);

    /**
     * 创建分享链接
     *
     * @param cookies
     * @param shareId
     * @return
     */
    JSONObject getShareUrl(String cookies, String shareId);

    /**
     * 获取指定名称的分享列表
     *
     * @param cookies
     * @param name
     * @return
     */
    List<JSONObject> getShareList(String cookies, String name);

    /**
     *
     */
    void pushWxMsg();


    /**
     * 设置header请求头
     *
     * @param cookies cookies
     * @return
     */
    Map<String, String> getHeader(String cookies);
}
