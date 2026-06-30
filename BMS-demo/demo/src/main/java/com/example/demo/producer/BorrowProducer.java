package com.example.demo.producer;

import com.example.demo.config.RedisUtil;
import com.example.demo.entity.BorrowRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class BorrowProducer {

    private static final Logger log = LoggerFactory.getLogger(BorrowProducer.class);

    private final RocketMQTemplate rocketMQTemplate;

    @Resource
    private RedisUtil redisUtil;

    @Value("${rocketmq.producer.group:test-producer-group}")
    private String producerGroup;

    private static final String BORROW_TOPIC = "borrow-topic";
    private static final String RETURN_TOPIC = "return-topic";

    private static final String PRODUCER_SEND_SUCCESS = "monitor:producer:send_success";
    private static final String PRODUCER_SEND_FAIL = "monitor:producer:send_fail";
    private static final String PRODUCER_SEND_TIME = "monitor:producer:send_time";

    public BorrowProducer(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    public void sendBorrowMessage(BorrowRecord record) {
        long startTime = System.currentTimeMillis();
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            String json = mapper.writeValueAsString(record);
            rocketMQTemplate.convertAndSend(BORROW_TOPIC, json);
            
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(true, duration);
            
            log.info("发送借阅消息成功：用户ID={}, 图书ID={}, 耗时: {}ms", 
                    record.getUserId(), record.getBookId(), duration);
        } catch (JsonProcessingException e) {
            recordMonitor(false, System.currentTimeMillis() - startTime);
            log.error("序列化借阅记录失败", e);
            throw new RuntimeException("序列化借阅记录失败", e);
        } catch (Exception e) {
            recordMonitor(false, System.currentTimeMillis() - startTime);
            log.error("发送借阅消息失败", e);
            throw new RuntimeException("发送借阅消息失败", e);
        }
    }

    public void sendReturnMessage(BorrowRecord record) {
        long startTime = System.currentTimeMillis();
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            String json = mapper.writeValueAsString(record);
            rocketMQTemplate.convertAndSend(RETURN_TOPIC, json);
            
            long duration = System.currentTimeMillis() - startTime;
            recordMonitor(true, duration);
            
            log.info("发送归还消息成功：记录ID={}, 用户ID={}, 图书ID={}, 耗时: {}ms", 
                    record.getId(), record.getUserId(), record.getBookId(), duration);
        } catch (JsonProcessingException e) {
            recordMonitor(false, System.currentTimeMillis() - startTime);
            log.error("序列化归还记录失败", e);
            throw new RuntimeException("序列化归还记录失败", e);
        } catch (Exception e) {
            recordMonitor(false, System.currentTimeMillis() - startTime);
            log.error("发送归还消息失败", e);
            throw new RuntimeException("发送归还消息失败", e);
        }
    }

    private void recordMonitor(boolean success, long duration) {
        try {
            if (success) {
                redisUtil.increment(PRODUCER_SEND_SUCCESS, 1);
            } else {
                redisUtil.increment(PRODUCER_SEND_FAIL, 1);
            }
            redisUtil.increment(PRODUCER_SEND_TIME, duration);
        } catch (Exception e) {
            log.warn("记录Producer监控失败: {}", e.getMessage());
        }
    }
}