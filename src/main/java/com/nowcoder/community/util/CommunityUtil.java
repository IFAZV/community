package com.nowcoder.community.util;

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.DigestUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CommunityUtil {

    //生成随机字符串
    public static String generateUuid() {
        return UUID.randomUUID().toString().replace("-", "");//去除’-‘
    }

    //MD5加密
    //hello abc123def456 易破解
    //hello + 3e4sB(salt) 更难破解
    public static String md5(String key) {
        if (StringUtils.isBlank(key)) {//key == null || key.length() == 0 ||key == ' '
            return "";
        }
        return DigestUtils.md5DigestAsHex(key.getBytes()/*数据转换为bytes形式*/);//返回md5加密结
    }

    public static String getJSONString(int code, String msg, Map<String, Object> map) {
        JSONObject json = new JSONObject();
        json.put("code", code);
        json.put("msg", msg);
        if (map != null) {
            for (String key : map.keySet()) {
                json.put(key, map.get(key));
            }
        }
        return json.toString();
    }

    public static String getJSONString(int code, String msg) {
        return getJSONString(code, msg, null);
    }

    public static String getJSONString(int code) {
        return getJSONString(code, null);
    }

    public static void main(String[] args) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", "lmx");
        map.put("age", 18);
        System.out.println(getJSONString(0,"ok",map));
    }

}
