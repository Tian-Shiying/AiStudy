package com.example.demo.service.common;

import com.example.demo.model.common.AssistantChatMessage;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

/**
 * AI 助手 Prompt 构建工具类
 * 统一处理多轮对话历史的解析与格式化
 */
@Slf4j
public class AssistantPromptBuilder {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private AssistantPromptBuilder() {
        // 工具类禁止实例化
    }

    /**
     * 解析前端传入的历史对话 JSON 字符串
     *
     * @param historyJson JSON 格式历史消息，如 [{"role":"user","content":"..."}, {"role":"assistant","content":"..."}]
     * @return 历史消息列表，解析失败或为空时返回空列表
     */
    public static List<AssistantChatMessage> parseHistory(String historyJson) {
        if (historyJson == null || historyJson.isBlank() || "[]".equals(historyJson.trim())) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(historyJson, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("解析历史对话 JSON 失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * 将历史消息格式化为 Prompt 中的对话上下文文本
     *
     * @param history 历史消息列表
     * @return 格式化后的对话上下文文本
     */
    public static String buildHistoryContext(List<AssistantChatMessage> history) {
        if (history == null || history.isEmpty()) {
            return "（当前为新一轮对话，暂无历史上下文）";
        }
        StringBuilder sb = new StringBuilder();
        for (AssistantChatMessage msg : history) {
            if (msg == null || msg.getContent() == null || msg.getContent().isBlank()) {
                continue;
            }
            String label;
            if (msg.isUser()) {
                label = "玩家";
            } else if (msg.isAssistant()) {
                label = "助手";
            } else {
                label = "系统";
            }
            sb.append(label).append("：").append(msg.getContent().trim()).append("\n");
        }
        return sb.toString();
    }

    /**
     * 构建完整 Prompt：系统提示 + 上下文 + 历史对话 + 当前问题
     *
     * @param systemPrompt 系统提示/角色设定
     * @param context      外部上下文（如 WIKI 信息、RAG 资料、数据库概要）
     * @param history      历史消息列表
     * @param question     当前问题
     * @return 完整 Prompt 文本
     */
    public static String buildPrompt(String systemPrompt, String context, List<AssistantChatMessage> history, String question) {
        String historyContext = buildHistoryContext(history);
        String safeQuestion = (question != null && !question.isBlank()) ? question : "请描述你的问题";

        StringBuilder sb = new StringBuilder();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            sb.append(systemPrompt.trim()).append("\n\n");
        }
        if (context != null && !context.isBlank()) {
            sb.append("【参考资料】\n").append(context.trim()).append("\n\n");
        }
        sb.append("【对话上下文】\n").append(historyContext).append("\n");
        sb.append("【玩家问题】").append(safeQuestion);
        return sb.toString();
    }
}
