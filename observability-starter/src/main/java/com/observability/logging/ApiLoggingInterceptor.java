package com.observability.logging;

import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ApiLoggingInterceptor implements HandlerInterceptor {

    private final StructuredLogger structuredLogger;

    public ApiLoggingInterceptor(StructuredLogger structuredLogger) {
        this.structuredLogger = structuredLogger;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        structuredLogger.apiStart(request);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        structuredLogger.apiEnd(response);
    }
    
}