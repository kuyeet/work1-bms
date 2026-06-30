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
@RocketMQMessageListener(topic = "borrow-topic", consumerGroup = "borrow-consumer-group")
public class BorrowConsumer implements RocketMQListener<String> {

    private static final Logger log = LoggerFactory.getLogger(BorrowConsumer.class);
    
    @Resource
    private RedisUtil redisUtil;

    private final ObjectMapper objectMapper;

    private static final String CONSUMER_BORROW_SUCCESS = "monitor:consumer:borrow_success";
    private static final String CONSUMER_BORROW_FAIL = "monitor:consumer:borrow_fail";
    private static final String CONSUMER_BORROW_TIME = "monitor:consumer:borrow_time";
    private static final String CONSUMER_BORROW_DEAD_LETTER = "monitor:consumer:borrow_dead_letter";

    public BorrowConsumer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void onMessage(String message) {
        long startTime = System.currentTimeMillis();
        try {
            BorrowRecord record = objectMapper.readValue(message, BorrowRecord.class);
            
            log.info("收到借阅消息：用户ID={}, 图书ID={}, 借阅日期={}, 应还日期={}",
                    record.getUserId(), record.getBookId(), record.getBorrowDate(), record.getDueDate());
            
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(true, duration);
            
            log.info("处理借阅消息成功，耗时: {}ms", duration);
        } catch (JsonProcessingException e) {
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(false, duration);
            saveDeadLetter(message, e.getMessage());
            log.error("解析借阅消息失败: {}, 耗时: {}ms", message, duration, e);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(false, duration);
            saveDeadLetter(message, e.getMessage());
            log.error("处理借阅消息失败: {}, 耗时: {}ms", message, duration, e);
        }
    }

    private void recordMonitor(boolean success, long duration) {
        try {
            if (success) {
                redisUtil.increment(CONSUMER_BORROW_SUCCESS, 1);
            } else {
                redisUtil.increment(CONSUMER_BORROW_FAIL, 1);
            }
            redisUtil.increment(CONSUMER_BORROW_TIME, duration);
        } catch (Exception e) {
            log.warn("记录BorrowConsumer监控失败: {}", e.getMessage());
        }
    }

    private void saveDeadLetter(String message, String error) {
        try {
            String deadLetter = "{\"message\":\"" + message.replace("\"", "\\\"") 
                    + "\",\"error\":\"" + error.replace("\"", "\\\"") 
                    + "\",\"time\":\"" + java.time.LocalDateTime.now().toString() + "\"}";
            redisUtil.set(CONSUMER_BORROW_DEAD_LETTER + ":" + System.currentTimeMillis(), deadLetter, 86400L);
        } catch (Exception e) {
            log.warn("保存死信消息失败: {}", e.getMessage());
        }
    }
}