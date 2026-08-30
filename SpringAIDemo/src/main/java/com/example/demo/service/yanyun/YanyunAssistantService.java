package com.example.demo.service.yanyun;

import com.example.demo.config.YanyunAssistantConfig;
import com.example.demo.model.common.AssistantChatMessage;
import com.example.demo.service.common.AssistantPromptBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.List;

/**
 * 燕云十六声 AI 攻略助手服务
 * 组合 RAG 检索、多轮对话历史与 DeepSeek AI 模型提供问答能力
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YanyunAssistantService {

    private final DeepSeekChatModel chatModel;
    private final YanyunRagService ragService;

    /**
     * 同步问答（无历史，兼容旧调用）
     */
    public String askGuide(String question) {
        return askGuide(question, Collections.emptyList());
    }

    /**
     * 同步问答（支持多轮历史）
     */
    public String askGuide(String question, List<AssistantChatMessage> history) {
        log.info("[AI-Call] 准备调用 DeepSeek 模型, 问题: {}", question);
        String promptText = buildPrompt(question, history);
        long startTime = System.currentTimeMillis();
        try {
            String response = chatModel.call(promptText);
            long duration = System.currentTimeMillis() - startTime;
            log.info("[AI-Call] DeepSeek 调用成功, 耗时: {}ms, 响应长度: {}", duration, response.length());
            return response;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[AI-Call] DeepSeek 调用失败, 耗时: {}ms, 错误: {}", duration, e.getMessage(), e);
            // 降级：返回检索到的资料摘要
            return fallbackResponse(question);
        }
    }

    /**
     * 流式问答（无历史，兼容旧调用）
     */
    public Flux<ChatResponse> askGuideStream(String question) {
        return askGuideStream(question, Collections.emptyList());
    }

    /**
     * 流式问答（支持多轮历史）
     */
    public Flux<ChatResponse> askGuideStream(String question, List<AssistantChatMessage> history) {
        log.info("[AI-Call] 准备调用 DeepSeek 流式模型, 问题: {}", question);
        String promptText = buildPrompt(question, history);
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt)
                .doOnNext(response -> log.debug("[AI-Call] 接收到流式响应片段"))
                .onErrorResume(e -> {
                    log.error("[AI-Call] DeepSeek 流式调用失败: {}", e.getMessage(), e);
                    return Flux.empty();
                });
    }

    /**
     * 构建 Prompt
     */
    private String buildPrompt(String question, List<AssistantChatMessage> history) {
        String safeQuestion = (question != null && !question.isBlank()) ? question : "请介绍燕云十六声";
        String context = ragService.retrieveContext(safeQuestion);
        String historyContext = AssistantPromptBuilder.buildHistoryContext(history);

        if (context != null && !context.isBlank()) {
            return String.format(YanyunAssistantConfig.RAG_GUIDE_TEMPLATE, context, historyContext, safeQuestion);
        } else {
            return String.format(YanyunAssistantConfig.DIRECT_GUIDE_TEMPLATE, historyContext, safeQuestion);
        }
    }

    /**
     * 降级响应：当 AI 不可用时，返回检索资料
     */
    private String fallbackResponse(String question) {
        var results = ragService.search(question, YanyunAssistantConfig.MAX_RETRIEVAL_DOCS);
        if (results.isEmpty()) {
            return "抱歉，当前无法连接 AI 服务，且未找到相关资料。请稍后重试。";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("（AI 服务暂时不可用，以下为知识库检索结果）\n\n");
        for (int i = 0; i < results.size(); i++) {
            var doc = results.get(i).getDocument();
            sb.append("【").append(doc.getTitle()).append("】\n");
            sb.append(doc.getContent()).append("\n\n");
        }
        return sb.toString();
    }
}
