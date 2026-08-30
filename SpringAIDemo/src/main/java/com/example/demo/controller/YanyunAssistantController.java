package com.example.demo.controller;

import com.example.demo.model.common.AssistantChatMessage;
import com.example.demo.service.common.AssistantPromptBuilder;
import com.example.demo.service.yanyun.YanyunAssistantService;
import com.example.demo.service.yanyun.YanyunDatabaseService;
import com.example.demo.service.yanyun.YanyunKnowledgeBaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 燕云十六声攻略助手控制器
 * 提供 AI 问答（支持多轮对话历史）和知识库状态查询
 */
@RestController
@RequestMapping("/yanyun")
@RequiredArgsConstructor
public class YanyunAssistantController {

    private final YanyunAssistantService assistantService;
    private final YanyunDatabaseService databaseService;
    private final YanyunKnowledgeBaseService knowledgeBaseService;

    // ========== AI 问答 ==========

    /**
     * 攻略问答 - 同步调用（POST，支持历史）
     */
    @PostMapping("/guide")
    public Map<String, Object> askGuide(@RequestBody Map<String, String> request) {
        String question = request.getOrDefault("question", "请介绍燕云十六声");
        List<AssistantChatMessage> history = AssistantPromptBuilder.parseHistory(request.get("history"));
        try {
            String response = assistantService.askGuide(question, history);
            return success(Map.of(
                    "content", response,
                    "gameName", "燕云十六声",
                    "question", question,
                    "responseType", "yanyun_guide"
            ));
        } catch (Exception e) {
            return error("攻略查询失败：" + e.getMessage());
        }
    }

    /**
     * 攻略问答 - GET 方式（简化测试，支持历史）
     */
    @GetMapping("/guide")
    public Map<String, Object> askGuideGet(
            @RequestParam(value = "question", defaultValue = "请介绍燕云十六声") String question,
            @RequestParam(value = "history", required = false) String historyJson) {
        try {
            List<AssistantChatMessage> history = AssistantPromptBuilder.parseHistory(historyJson);
            String response = assistantService.askGuide(question, history);
            return success(Map.of(
                    "content", response,
                    "gameName", "燕云十六声",
                    "question", question,
                    "responseType", "yanyun_guide"
            ));
        } catch (Exception e) {
            return error("攻略查询失败：" + e.getMessage());
        }
    }

    /**
     * 攻略问答 - 流式响应 (SSE，支持历史)
     */
    @GetMapping("/guide/stream")
    public Flux<ChatResponse> askGuideStream(
            @RequestParam(value = "question", defaultValue = "请介绍燕云十六声") String question,
            @RequestParam(value = "history", required = false) String historyJson) {
        List<AssistantChatMessage> history = AssistantPromptBuilder.parseHistory(historyJson);
        return assistantService.askGuideStream(question, history)
                .onErrorResume(e -> Flux.empty());
    }

    // ========== 知识库状态 ==========

    /**
     * 获取知识库统计信息
     */
    @GetMapping("/wiki-info")
    public Map<String, Object> getWikiInfo() {
        try {
            var stats = databaseService.getStats();
            Map<String, Object> data = new HashMap<>(stats);
            data.put("indexedDocuments", knowledgeBaseService.getTotalDocs());
            return success(data);
        } catch (Exception e) {
            return error("获取知识库信息失败：" + e.getMessage());
        }
    }

    /**
     * 强制刷新知识库索引
     */
    @PostMapping("/wiki-info/refresh")
    public Map<String, Object> refreshWikiInfo() {
        try {
            knowledgeBaseService.buildIndex();
            var stats = databaseService.getStats();
            Map<String, Object> data = new HashMap<>(stats);
            data.put("indexedDocuments", knowledgeBaseService.getTotalDocs());
            data.put("refreshedAt", Instant.now().toEpochMilli());
            return success(data);
        } catch (Exception e) {
            return error("刷新知识库失败：" + e.getMessage());
        }
    }

    // ========== 响应辅助方法 ==========

    private Map<String, Object> success() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }

    private Map<String, Object> success(Object data) {
        Map<String, Object> result = success();
        result.put("data", data);
        return result;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("error", message);
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }
}
