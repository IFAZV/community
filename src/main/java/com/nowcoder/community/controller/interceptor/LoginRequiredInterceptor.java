package com.nowcoder.community.controller.interceptor;

import com.nowcoder.community.annotation.LoginRequired;
import com.nowcoder.community.util.HostHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Component
public class LoginRequiredInterceptor implements HandlerInterceptor {

    @Autowired
    private HostHolder hostHolder;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if(handler instanceof HandlerMethod){
            HandlerMethod handlerMethod = (HandlerMethod)handler;//参数默认为object方法，必须告诉编译器具体方法然后转换
            Method method = handlerMethod.getMethod();//Method是存储方法全部信息的类
            LoginRequired loginRequired = method.getAnnotation(LoginRequired.class);//尝试取出自定义的标记注解
            if(loginRequired != null && hostHolder.getUser() == null){//如果有方法相应注解并且用户没登陆
                response.sendRedirect(request.getContextPath()+"/login");//重定向到登陆页面，前面一长串是“http:/localhost...”等项目路径
                return false;//拦截请求
            }
        }
        return true;
    }
}
