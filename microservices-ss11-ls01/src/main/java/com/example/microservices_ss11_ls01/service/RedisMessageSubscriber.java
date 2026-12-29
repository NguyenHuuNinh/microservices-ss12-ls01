package com.example.microservices_ss11_ls01.service;

import com.example.microservices_ss11_ls01.dto.AlertMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisMessageSubscriber implements MessageListener {

    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String body = new String(message.getBody());
            AlertMessage alert = objectMapper.readValue(body, AlertMessage.class);

            System.out.println("=== THÔNG BÁO DASHBOARD QUẢN LÝ ===");
            System.out.println("  Type    : " + alert.getType());
            System.out.println("  Nội dung: " + alert.getMessage());
            System.out.println("===================================");
        } catch (Exception e) {
            System.err.println("Lỗi đọc message từ Redis Pub/Sub: " + e.getMessage());
        }
    }
}