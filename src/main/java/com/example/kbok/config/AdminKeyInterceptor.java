package com.example.kbok.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AdminKeyInterceptor implements HandlerInterceptor {
    
    private static final String HEADER_NAME = "X-Admin-Key";

    private final byte[] adminKey;

    public AdminKeyInterceptor(@Value("${kbok.admin.key:}") String adminKey){
        this.adminKey = adminKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler){
        String requestKey = request.getHeader(HEADER_NAME);
        
        if (adminKey.length == 0 || requestKey == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        boolean matched = MessageDigest.isEqual(adminKey, requestKey.getBytes(StandardCharsets.UTF_8));

        if(!matched){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        return true;
    }
}
