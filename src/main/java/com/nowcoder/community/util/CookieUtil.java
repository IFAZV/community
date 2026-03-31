package com.nowcoder.community.util;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

/**
 * 从request中提取名字为name的cookie的值
 * cookie本质是键值对
 */
public class CookieUtil {
    public static String getValue(HttpServletRequest request,String name){
        if(request == null||name==null){
            throw new IllegalArgumentException("参数为空");
        }

        Cookie[] cookies = request.getCookies();
        if(cookies!=null){
            for(Cookie cookie:cookies){
                if(name.equals(cookie.getName())){
                    return cookie.getValue();//cookie类内部的getValue
                }
            }
        }

        return null;
    }
}
