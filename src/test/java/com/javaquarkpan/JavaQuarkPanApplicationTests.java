package com.javaquarkpan;

import cn.hutool.core.net.URLEncodeUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSONObject;
import com.javaquarkpan.service.QuarkPanService;
import com.javaquarkpan.service.QuarkSearchService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@SpringBootTest
class JavaQuarkPanApplicationTests {


    @Resource
    private QuarkPanService quarkPanService;

    @Resource
    private QuarkSearchService quarkSearchService;

    @Test
    void contextLoads() {
        String name = "南京照相馆";
        String cookies = "";

        List<JSONObject> jsonObjectList = quarkSearchService.funletuSearchList(name);
//        List<JSONObject> jsonObjectList = quarkSearchService.djSearchList(name);
        String myFileId = "";
        String prefix = ">>>>>>>>>>>>>搜索结果<<<<<<<<<<<<";
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(prefix).append("\r");
        for (JSONObject jsonObject : jsonObjectList) {
            String url = jsonObject.getString("url");
            String title = jsonObject.getString("title");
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
            String quarkFile = quarkPanService.createQuarkFile(cookies, null, myFileId);
            //转存
            String uploadTaskId = quarkPanService.quarkPanUpload(cookies, pwdId, quarkFile, token, arrayList, shareFidTokenList);
            //获取转存结果和转存文件id
            List<String> panUploadFileIdList = quarkPanService.checkQuarkPanUpload(cookies, uploadTaskId, 1);
            if (panUploadFileIdList.isEmpty()) {
                continue;
            }
            quarkPanService.deleteQuarkFile(cookies, panUploadFileIdList.get(0));
            //创建分享
            String shareTaskId = quarkPanService.createShare(cookies, panUploadFileIdList, title);
            //获取分享结果和分享id
            List<String> shareIdList = quarkPanService.checkQuarkPanUpload(cookies, shareTaskId, 0);
            if (shareIdList.isEmpty()) {
                continue;
            }
            for (String s : shareIdList) {
                JSONObject shareJson = quarkPanService.getShareUrl(cookies, s);
                String title1 = shareJson.getString("title");
                String shareUrl = shareJson.getString("share_url");
                stringBuilder.append(title1).append("\r").append(shareUrl).append("\r");
            }
        }
    }


    @Test
    void test() {
        String name = "中xW";
        System.out.println(name.toUpperCase());

    }

}
