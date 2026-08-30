package com.example.demo.model.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一的 AI 助手对话消息模型
 * 用于在各游戏助手之间传递多轮对话历史
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantChatMessage {

    /**
     * 消息角色：user（玩家）/ assistant（AI 助手）/ system（系统提示，可选）
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息时间戳（毫秒，可选）
     */
    private Long timestamp;

    /**
     * 判断是否为玩家消息
     */
    public boolean isUser() {
        return "user".equalsIgnoreCase(role);
    }

    /**
     * 判断是否为 AI 助手消息
     */
    public boolean isAssistant() {
        return "assistant".equalsIgnoreCase(role) || "ai".equalsIgnoreCase(role);
    }
}
