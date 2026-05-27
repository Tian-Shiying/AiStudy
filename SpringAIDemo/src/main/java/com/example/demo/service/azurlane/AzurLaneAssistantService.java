package com.example.demo.service.azurlane;

import com.example.demo.config.GameAssistantConfig;
import com.example.demo.service.wiki.WikiCrawlerService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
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
        String promptText = buildPrompt(question);
        return chatModel.call(promptText);
    }

    public Flux<ChatResponse> askGuideStream(String question) {
        String promptText = buildPrompt(question);
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt);
    }

    private String buildPrompt(String question) {
        WikiCrawlerService.WikiInfo wikiInfo = wikiCrawlerService.fetchWikiInfo();
        String wikiContext = buildWikiContext(wikiInfo);
        String safeQuestion = (question != null && !question.isBlank()) ? question : "请描述你的问题";

        return String.format(
                GameAssistantConfig.AZUR_LANE_GUIDE_TEMPLATE,
                wikiContext,
                safeQuestion
        );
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
