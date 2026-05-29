package com.example.ai;

import com.example.common.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * AI 智能助手接口
 * POST /ai/chat  →  发送问题，返回 AI 回答
 */
@RestController
@RequestMapping("/ai")
public class AIController {

    @Resource
    private AIChatService aiChatService;

    @PostMapping("/chat")
    public Result chat(@RequestBody AIChatRequest request) {
        if (request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
            return Result.error("问题不能为空");
        }
        String reply = aiChatService.chat(request);
        return Result.success(reply);
    }
}
