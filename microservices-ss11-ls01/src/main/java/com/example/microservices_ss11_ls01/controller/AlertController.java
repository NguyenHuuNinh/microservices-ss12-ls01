package com.example.microservices_ss11_ls01.controller;

import com.example.microservices_ss11_ls01.dto.AlertMessage;
import com.example.microservices_ss11_ls01.service.RedisMessagePublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final RedisMessagePublisher publisher;

    @PostMapping
    public ResponseEntity<String> sendAlert(@RequestBody AlertMessage alertMessage) {
        publisher.publish(alertMessage);
        return ResponseEntity.ok("Đã gửi thông báo đến kênh : " + alertMessage.getTopicListen());
    }
}