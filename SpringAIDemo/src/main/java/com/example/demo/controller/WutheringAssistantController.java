package com.example.demo.controller;

import com.example.demo.model.common.AssistantChatMessage;
import com.example.demo.service.common.AssistantPromptBuilder;
import com.example.demo.service.wuthering.WutheringAssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 鸣潮攻略助手控制器
 * 提供基于角色数据库的 AI 攻略问答服务（支持多轮对话历史）
 */
@RestController
@RequestMapping("/wuthering")
@RequiredArgsConstructor
public class WutheringAssistantController {

    private final WutheringAssistantService wutheringAssistantService;

    /**
     * 攻略问答 - 同步调用（支持历史）
     */
    @GetMapping("/guide")
    public Map<String, Object> askGuide(
            @RequestParam(value = "question", defaultValue = "推荐一个新手配队") String question,
            @RequestParam(value = "history", required = false) String historyJson) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<AssistantChatMessage> history = AssistantPromptBuilder.parseHistory(historyJson);
            String response = wutheringAssistantService.askGuide(question, history);
            result.put("success", true);
            result.put("data", Map.of(
                    "content", response,
                    "gameName", "鸣潮",
                    "question", question,
                    "responseType", "wuthering_guide"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "攻略查询失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        return result;
    }

    /**
     * 攻略问答 - 流式响应（支持历史）
     */
    @GetMapping("/guide/stream")
    public Flux<ChatResponse> askGuideStream(
            @RequestParam(value = "question", defaultValue = "推荐一个新手配队") String question,
            @RequestParam(value = "history", required = false) String historyJson) {
        List<AssistantChatMessage> history = AssistantPromptBuilder.parseHistory(historyJson);
        return wutheringAssistantService.askGuideStream(question, history)
                .onErrorResume(e -> Flux.empty());
    }

    /**
     * 获取数据库概要信息
     */
    @GetMapping("/wiki-info")
    public Map<String, Object> getWikiInfo() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", Map.of(
                "gameName", "鸣潮",
                "description", "鸣潮角色/声骸/武器数据库",
                "fetchTime", Instant.now().toString()
        ));
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }

    /**
     * 强制刷新（实际为重载数据提示）
     */
    @PostMapping("/wiki-info/refresh")
    public Map<String, Object> refreshWikiInfo() {
        return getWikiInfo();
    }
}
