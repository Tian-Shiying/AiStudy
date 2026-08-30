package com.example.demo.service.azurlane;

import com.example.demo.config.GameAssistantConfig;
import com.example.demo.service.wiki.WikiCrawlerService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;
import java.util.Map;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 碧蓝航线攻略助手服务
 * 组合 WIKI 抓取服务与 DeepSeek AI 模型提供问答能力
 */
@Service
@RequiredArgsConstructor
public class AzurLaneAssistantService {

    private final DeepSeekChatModel chatModel;
    private final WikiCrawlerService wikiCrawlerService;

    public String askGuide(String question) {
        return askGuide(question, null);
    }

    public String askGuide(String question, List<Map<String, String>> history) {
        String promptText = buildPrompt(question, history);
        return chatModel.call(promptText);
    }

    public Flux<ChatResponse> askGuideStream(String question) {
        return askGuideStream(question, null);
    }

    public Flux<ChatResponse> askGuideStream(String question, List<Map<String, String>> history) {
        String promptText = buildPrompt(question, history);
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt);
    }

    private String buildPrompt(String question, List<Map<String, String>> history) {
        WikiCrawlerService.WikiInfo wikiInfo = wikiCrawlerService.fetchWikiInfo();
        String wikiContext = buildWikiContext(wikiInfo);
        String historyContext = buildHistoryContext(history);
        String safeQuestion = (question != null && !question.isBlank()) ? question : "请描述你的问题";

        return String.format(
                GameAssistantConfig.AZUR_LANE_GUIDE_TEMPLATE,
                wikiContext,
                historyContext,
                safeQuestion
        );
    }

    private String buildHistoryContext(List<Map<String, String>> history) {
        if (history == null || history.isEmpty()) {
            return "（当前为新一轮对话，暂无历史上下文）";
        }
        StringBuilder sb = new StringBuilder();
        for (Map<String, String> turn : history) {
            String role = turn.getOrDefault("role", "user");
            String content = turn.getOrDefault("content", "");
            if (content.isBlank()) continue;
            String label = "user".equals(role) ? "玩家" : "助手";
            sb.append(label).append("：").append(content).append("\n");
        }
        return sb.toString();
    }

    public WikiCrawlerService.WikiInfo getCurrentWikiInfo() {
        return wikiCrawlerService.fetchWikiInfo();
    }

    public WikiCrawlerService.WikiInfo refreshWikiInfo() {
        return wikiCrawlerService.refreshWikiInfo();
    }

    private String buildWikiContext(WikiCrawlerService.WikiInfo wikiInfo) {
        String formatted = wikiInfo.toFormattedString();
        if (formatted.isBlank()) {
            return "（WIKI 信息暂时无法获取，请基于你的知识回答）";
        }
        return formatted;
    }
}
