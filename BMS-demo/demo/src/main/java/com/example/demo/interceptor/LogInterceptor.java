package com.example.demo.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.example.demo.config.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LogInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LogInterceptor.class);

    @Resource
    private RedisUtil redisUtil;

    private static final String REQUEST_COUNTER_KEY = "monitor:request:total";
    private static final String REQUEST_TIME_KEY = "monitor:request:time";
    private static final String STATUS_PREFIX = "monitor:status:";

    private final ConcurrentHashMap<String, Long> startTimeMap = new ConcurrentHashMap<>();


    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String requestId = generateRequestId(request);
        long startTime = System.currentTimeMillis();
        startTimeMap.put(requestId, startTime);
        log.info("请求开始: {} {}, 请求ID: {}", request.getMethod(), request.getRequestURI(), requestId);
        return true;
    }


    public void afterCompletion(HttpServletRequest request, @NonNull HttpServletResponse response, Object handler, Exception ex) throws Exception {
        String requestId = generateRequestId(request);
        Long startTime = startTimeMap.remove(requestId);
        long duration = startTime != null ? (System.currentTimeMillis() - startTime) : 0;

        int status = response.getStatus();
        String method = request.getMethod();
        String uri = request.getRequestURI();

        try {
            if (!uri.startsWith("/monitor")) {
                redisUtil.increment(REQUEST_COUNTER_KEY, 1);
                redisUtil.increment(REQUEST_TIME_KEY, duration);
                redisUtil.increment(STATUS_PREFIX + status, 1);
            }
        } catch (Exception e) {
            log.warn("记录请求监控失败: {}", e.getMessage());
        }

        if (ex != null) {
            log.error("请求异常: {} {} , 耗时: {}ms, 错误: {}", method, uri, duration, ex.getMessage(), ex);
        } else {
            log.info("请求结束: {} {}, 状态码: {}, 耗时: {}ms", method, uri, status, duration);
        }
    }

    private String generateRequestId(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        String timestamp = String.valueOf(System.currentTimeMillis());
        return remoteAddr.replace(".", "") + "-" + timestamp.substring(timestamp.length() - 8);
    }
}