package org.book.saunaai.controller;

import org.book.saunaai.vo.RestBean;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class TestController {

    @GetMapping("/health")
    public RestBean<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("timestamp", LocalDateTime.now());
        data.put("message", "汗蒸馆会员管理系统运行正常");
        return new RestBean<>(200, "ok", data);
    }

    @GetMapping("/hello")
    public RestBean<String> hello() {
        return new RestBean<>(200, "ok", "Hello, 汗蒸馆会员管理系统!");
    }
}
