package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.config.RedisUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/monitor")
public class MonitorController {

    @Resource
    private RedisUtil redisUtil;

    @GetMapping
    public Result getMonitorData() {
        Map<String, Object> result = new HashMap<>();

        result.put("request", buildRequestStats());
        result.put("producer", buildProducerStats());
        result.put("consumer", buildConsumerStats());

        return Result.success(result);
    }

    private long getLong(String key) {
        Object value = redisUtil.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return 0;
    }

    private Map<String, Object> buildRequestStats() {
        Map<String, Object> stats = new HashMap<>();
        try {
            long totalRequests = getLong("monitor:request:total");
            long totalTime = getLong("monitor:request:time");

            stats.put("total", totalRequests);
            stats.put("totalTime", totalTime);
            
            if (totalRequests > 0) {
                stats.put("avgTime", totalTime / totalRequests);
            } else {
                stats.put("avgTime", 0);
            }

            for (int status : new int[]{200, 400, 401, 403, 404, 500}) {
                stats.put("status_" + status, getLong("monitor:status:" + status));
            }
        } catch (Exception e) {
            stats.put("error", e.getMessage());
        }
        return stats;
    }

    private Map<String, Object> buildProducerStats() {
        Map<String, Object> stats = new HashMap<>();
        try {
            long sendSuccess = getLong("monitor:producer:send_success");
            long sendFail = getLong("monitor:producer:send_fail");
            long sendTime = getLong("monitor:producer:send_time");

            stats.put("sendSuccess", sendSuccess);
            stats.put("sendFail", sendFail);
            stats.put("sendTime", sendTime);

            long total = sendSuccess + sendFail;
            stats.put("total", total);
            
            if (total > 0) {
                stats.put("avgTime", sendTime / total);
            } else {
                stats.put("avgTime", 0);
            }
        } catch (Exception e) {
            stats.put("error", e.getMessage());
        }
        return stats;
    }

    private Map<String, Object> buildConsumerStats() {
        Map<String, Object> stats = new HashMap<>();
        try {
            long borrowSuccess = getLong("monitor:consumer:borrow_success");
            long borrowFail = getLong("monitor:consumer:borrow_fail");
            long borrowTime = getLong("monitor:consumer:borrow_time");

            long returnSuccess = getLong("monitor:consumer:return_success");
            long returnFail = getLong("monitor:consumer:return_fail");
            long returnTime = getLong("monitor:consumer:return_time");

            long totalBorrow = borrowSuccess + borrowFail;
            long totalReturn = returnSuccess + returnFail;
            long total = totalBorrow + totalReturn;

            Map<String, Object> borrowStats = new HashMap<>();
            borrowStats.put("success", borrowSuccess);
            borrowStats.put("fail", borrowFail);
            borrowStats.put("total", totalBorrow);
            borrowStats.put("totalTime", borrowTime);
            if (totalBorrow > 0) {
                borrowStats.put("avgTime", borrowTime / totalBorrow);
            } else {
                borrowStats.put("avgTime", 0);
            }

            Map<String, Object> returnStats = new HashMap<>();
            returnStats.put("success", returnSuccess);
            returnStats.put("fail", returnFail);
            returnStats.put("total", totalReturn);
            returnStats.put("totalTime", returnTime);
            if (totalReturn > 0) {
                returnStats.put("avgTime", returnTime / totalReturn);
            } else {
                returnStats.put("avgTime", 0);
            }

            stats.put("total", total);
            stats.put("borrow", borrowStats);
            stats.put("return", returnStats);
        } catch (Exception e) {
            stats.put("error", e.getMessage());
        }
        return stats;
    }
}