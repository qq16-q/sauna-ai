package org.book.saunaai.controller;

import org.book.saunaai.service.MemberAssistantService;
import org.book.saunaai.vo.RestBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 会员管理AI助手控制器
 */
@RestController
@RequestMapping("/ai")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class MemberAssistantController {
    private static final Logger logger = LoggerFactory.getLogger(MemberAssistantController.class);

    @Autowired
    private MemberAssistantService memberAssistantService;

    /**
     * AI聊天接口
     */
    @PostMapping("/chat")
    public RestBean<String> chat(@RequestBody ChatRequest request) {
        try {
            logger.info("收到会员管理AI聊天请求: {}", request.getMessage());

            // 使用 MemberAssistantService 处理用户输入
            String response = memberAssistantService.chat(request.getMessage());

            logger.info("AI回复: {}", response);

            return new RestBean<>(200, "ok", response);

        } catch (Exception e) {
            logger.error("会员管理AI聊天处理失败", e);
            return new RestBean<>(500, "AI服务暂时不可用，请稍后再试。错误：" + e.getMessage());
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public RestBean<String> health() {
        return new RestBean<>(200, "ok", "会员管理AI服务正常运行");
    }

    /**
     * 聊天请求对象
     */
    public static class ChatRequest {
        private String message;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
