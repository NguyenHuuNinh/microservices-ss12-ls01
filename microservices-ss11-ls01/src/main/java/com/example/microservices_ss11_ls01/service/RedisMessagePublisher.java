package com.example.microservices_ss11_ls01.service;

import com.example.microservices_ss11_ls01.dto.AlertMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisMessagePublisher {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public void publish(AlertMessage alertMessage) {
        try {
            String json = objectMapper.writeValueAsString(alertMessage);
            redisTemplate.convertAndSend(alertMessage.getTopicListen(), json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Lỗi chuyển đổi JSON: " + e.getMessage());
        }
    }
}