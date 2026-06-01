package com.qi.aichatserver.interceptor;

import com.qi.aichatcommon.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtTokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {
        String token = request.getHeader("Authorization");

        if(token==null||token.length()==0) {
            response.setStatus(401);
            return false;
        }

        if (token.startsWith("Bearer ")){
            token=token.substring(7);
        }

        try{
            Claims claims = JwtUtils.parseToken(token);
            request.setAttribute("userId",claims.get("userId"));
            request.setAttribute("username",claims.get("username"));
            return true;

        } catch (Exception e) {
            response.setStatus(401);
            return false;
        }
    }

}
