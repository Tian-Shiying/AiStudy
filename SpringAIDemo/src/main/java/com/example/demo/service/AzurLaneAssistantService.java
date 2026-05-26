package com.example.demo.service;

import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

/**
 * 碧蓝航线攻略助手服务接口
 */
public interface AzurLaneAssistantService {

    /**
     * 攻略问答 - 同步调用
     *
     * @param question 玩家问题
     * @return AI 生成的攻略回答
     */
    String askGuide(String question);

    /**
     * 攻略问答 - 流式响应
     *
     * @param question 玩家问题
     * @return 流式响应
     */
    Flux<ChatResponse> askGuideStream(String question);

    /**
     * 获取当前缓存的 WIKI 信息
     *
     * @return WIKI 信息
     */
    WikiCrawlerService.WikiInfo getCurrentWikiInfo();

    /**
     * 强制刷新 WIKI 缓存
     *
     * @return 刷新后的 WIKI 信息
     */
    WikiCrawlerService.WikiInfo refreshWikiInfo();
}
