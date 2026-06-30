package com.example.demo.consumer;

import com.example.demo.config.RedisUtil;
import com.example.demo.entity.BorrowRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@RocketMQMessageListener(topic = "return-topic", consumerGroup = "return-consumer-group")
public class ReturnConsumer implements RocketMQListener<String> {

    private static final Logger log = LoggerFactory.getLogger(ReturnConsumer.class);
    
    @Resource
    private RedisUtil redisUtil;

    private final ObjectMapper objectMapper;

    private static final String CONSUMER_RETURN_SUCCESS = "monitor:consumer:return_success";
    private static final String CONSUMER_RETURN_FAIL = "monitor:consumer:return_fail";
    private static final String CONSUMER_RETURN_TIME = "monitor:consumer:return_time";
    private static final String CONSUMER_RETURN_DEAD_LETTER = "monitor:consumer:return_dead_letter";

    public ReturnConsumer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void onMessage(String message) {
        long startTime = System.currentTimeMillis();
        try {
            BorrowRecord record = objectMapper.readValue(message, BorrowRecord.class);
            
            log.info("收到归还消息：记录ID={}, 用户ID={}, 图书ID={}, 归还日期={}, 状态={}, 罚款={}",
                    record.getId(), record.getUserId(), record.getBookId(),
                    record.getReturnDate(), record.getStatus(), record.getFine());
            
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(true, duration);
            
            log.info("处理归还消息成功，耗时: {}ms", duration);
        } catch (JsonProcessingException e) {
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(false, duration);
            saveDeadLetter(message, e.getMessage());
            log.error("解析归还消息失败: {}, 耗时: {}ms", message, duration, e);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(false, duration);
            saveDeadLetter(message, e.getMessage());
            log.error("处理归还消息失败: {}, 耗时: {}ms", message, duration, e);
        }
    }

    private void recordMonitor(boolean success, long duration) {
        try {
            if (success) {
                redisUtil.increment(CONSUMER_RETURN_SUCCESS, 1);
            } else {
                redisUtil.increment(CONSUMER_RETURN_FAIL, 1);
            }
            redisUtil.increment(CONSUMER_RETURN_TIME, duration);
        } catch (Exception e) {
            log.warn("记录ReturnConsumer监控失败: {}", e.getMessage());
        }
    }

    private void saveDeadLetter(String message, String error) {
        try {
            String deadLetter = "{\"message\":\"" + message.replace("\"", "\\\"") 
                    + "\",\"error\":\"" + error.replace("\"", "\\\"") 
                    + "\",\"time\":\"" + java.time.LocalDateTime.now().toString() + "\"}";
            redisUtil.set(CONSUMER_RETURN_DEAD_LETTER + ":" + System.currentTimeMillis(), deadLetter, 86400L);
        } catch (Exception e) {
            log.warn("保存死信消息失败: {}", e.getMessage());
        }
    }
}