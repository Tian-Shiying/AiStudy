package com.example.demo.controller;

import com.example.demo.service.azurlane.AzurLaneAssistantService;
import com.example.demo.service.wiki.WikiCrawlerService;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import lombok.RequiredArgsConstructor;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.time.format.DateTimeFormatter.ofPattern;

/**
 * 碧蓝航线攻略助手控制器
 * 提供基于 BWIKI 最新信息的 AI 攻略问答服务
 */
@RestController
@RequestMapping("/azur-lane")
@RequiredArgsConstructor
public class AzurLaneAssistantController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AzurLaneAssistantService azurLaneAssistantService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 攻略问答 - 同步调用
     *
     * @param question 玩家问题
     * @param history  JSON 格式的历史对话，如 [{"role":"user","content":"..."}, {"role":"assistant","content":"..."}]
     * @return 包含攻略的响应
     */
    @GetMapping("/guide")
    public Map<String, Object> askGuide(
            @RequestParam(value = "question", defaultValue = "当前有什么活动？") String question,
            @RequestParam(value = "history", required = false) String history) {

        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, String>> historyList = parseHistory(history);
            String response = azurLaneAssistantService.askGuide(question, historyList);

            result.put("success", true);
            result.put("data", Map.of(
                    "content", response,
                    "gameName", "碧蓝航线",
                    "question", question,
                    "responseType", "azur_lane_guide"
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
     * 攻略问答 - 流式响应
     *
     * @param question 玩家问题
     * @param history  JSON 格式的历史对话
     * @return 流式响应
     */
    @GetMapping("/guide/stream")
    public Flux<ChatResponse> askGuideStream(
            @RequestParam(value = "question", defaultValue = "当前有什么活动？") String question,
            @RequestParam(value = "history", required = false) String history) {

        List<Map<String, String>> historyList = parseHistory(history);
        return azurLaneAssistantService.askGuideStream(question, historyList)
                .onErrorResume(e -> Flux.empty());
    }

    /**
     * 解析前端传入的历史对话 JSON 字符串
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, String>> parseHistory(String history) {
        if (history == null || history.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(history, List.class);
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * 获取当前缓存的 WIKI 信息
     *
     * @return WIKI 信息
     */
    @GetMapping("/wiki-info")
    public Map<String, Object> getWikiInfo() {
        try {
            var wikiInfo = azurLaneAssistantService.getCurrentWikiInfo();
            return buildWikiResponse(wikiInfo, true, null);
        } catch (Exception e) {
            return buildWikiResponse(null, false, "获取 WIKI 信息失败：" + e.getMessage());
        }
    }

    /**
     * 强制刷新 WIKI 缓存
     *
     * @return 刷新后的 WIKI 信息
     */
    @PostMapping("/wiki-info/refresh")
    public Map<String, Object> refreshWikiInfo() {
        try {
            var wikiInfo = azurLaneAssistantService.refreshWikiInfo();
            return buildWikiResponse(wikiInfo, true, null);
        } catch (Exception e) {
            return buildWikiResponse(null, false, "刷新 WIKI 信息失败：" + e.getMessage());
        }
    }

    /**
     * 构建 WIKI 信息响应
     */
    private Map<String, Object> buildWikiResponse(WikiCrawlerService.WikiInfo wikiInfo, boolean success, String error) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("timestamp", Instant.now().toEpochMilli());

        if (!success) {
            result.put("error", error);
            return result;
        }

        String fetchTimeStr = "未知";
        if (wikiInfo != null && wikiInfo.fetchTime() > 0) {
            fetchTimeStr = DATE_TIME_FORMATTER
                    .format(Instant.ofEpochMilli(wikiInfo.fetchTime()).atZone(ZoneId.systemDefault()));
        }

        result.put("data", Map.of(
                "dailyReminder", wikiInfo != null ? wikiInfo.dailyReminder() : "",
                "recentActivities", wikiInfo != null ? wikiInfo.recentActivities() : java.util.Collections.emptyList(),
                "updateLogs", wikiInfo != null ? wikiInfo.updateLogs() : java.util.Collections.emptyList(),
                "fetchTime", fetchTimeStr,
                "rawText", wikiInfo != null ? wikiInfo.toFormattedString() : ""
        ));

        return result;
    }
}
