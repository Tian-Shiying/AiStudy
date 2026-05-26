package com.example.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Lenovo
 */
@RestController
@RequestMapping("/deepseek")
@RequiredArgsConstructor
public class ChatController {

    private final DeepSeekChatModel chatModel;

    @GetMapping("/ai/generate")
    public Map<String, Object> generate(@RequestParam(value = "message", defaultValue = "你是谁？") String message) {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("generation", chatModel.call(message));
            result.put("success", true);
        } catch (NonTransientAiException e) {
            result.put("success", false);
            result.put("error", "AI 服务调用失败：" + e.getMessage());
            if (e.getMessage().contains("Insufficient Balance")) {
                result.put("error", "账户余额不足，请充值后重试");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "发生错误：" + e.getMessage());
        }
        return result;
    }

    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "你是谁？") String message) {
        var prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }
}