package com.example.demo.service.impl;

import com.example.demo.config.GameAssistantConfig;
import com.example.demo.service.AzurLaneAssistantService;
import com.example.demo.service.WikiCrawlerService;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 碧蓝航线攻略助手服务实现类
 * 组合 WIKI 抓取服务与 DeepSeek AI 模型提供问答能力
 */
@Service
@RequiredArgsConstructor
public class AzurLaneAssistantServiceImpl implements AzurLaneAssistantService {

    private final DeepSeekChatModel chatModel;
    private final WikiCrawlerService wikiCrawlerService;

    @Override
    public String askGuide(String question) {
        String promptText = buildPrompt(question);
        return chatModel.call(promptText);
    }

    @Override
    public Flux<ChatResponse> askGuideStream(String question) {
        String promptText = buildPrompt(question);
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt);
    }

    /**
     * 构建 Prompt 文本
     */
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

    @Override
    public WikiCrawlerService.WikiInfo getCurrentWikiInfo() {
        return wikiCrawlerService.fetchWikiInfo();
    }

    @Override
    public WikiCrawlerService.WikiInfo refreshWikiInfo() {
        return wikiCrawlerService.refreshWikiInfo();
    }

    /**
     * 构建 WIKI 上下文字符串
     */
    private String buildWikiContext(WikiCrawlerService.WikiInfo wikiInfo) {
        String formatted = wikiInfo.toFormattedString();
        if (formatted.isBlank()) {
            return "（WIKI 信息暂时无法获取，请基于你的知识回答）";
        }
        return formatted;
    }
}
