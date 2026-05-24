package com.itheima.interceptor;

import com.itheima.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //1.先获取请求路径
        String uri = request.getRequestURI();

        //2.是否是登录请求 即是否包含login关键字
        if(uri.contains("/login")){
            log.info("登录请求: {}", uri);
            //3.如果是登录请求，则放行
            return true;
        }

        //4.不是登录请求，则进行token校验
        String token = request.getHeader("Token");

        //5.这个token是否存在 如果不存在,说明用户没登陆 响应401状态码
        if(token == null || token.isEmpty()){
            log.info("请求头token为空,响应401");
            response.setStatus(401);
            return false;
        }

        //6.如果存在，校验没通过，响应401状态码
        try {
            JwtUtils.parseJwt(token);
        } catch (Exception e) {
            log.info("请求头token非法,响应401");
            response.setStatus(401);
            return false;
        }

        //7.如果存在，校验通过，放行
        log.info("令牌合法,放行操作");
        return true;
    }
    }

