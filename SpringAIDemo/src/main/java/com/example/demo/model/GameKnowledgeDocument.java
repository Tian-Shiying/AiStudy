package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 通用游戏知识库文档
 * 支持任意游戏的攻略资料以统一格式接入
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameKnowledgeDocument {

    /** 文档唯一ID */
    private String id;

    /** 所属游戏，如 "原神"、"星穹铁道" */
    private String game;

    /** 分类，如 "角色"、"武器"、"副本" */
    private String category;

    /** 标题/名称 */
    private String title;

    /** 文档内容 */
    private String content;

    /** 额外元数据 */
    private Map<String, String> metadata;

    /** 检索权重 */
    @Builder.Default
    private double weight = 1.0;

    /**
     * 生成用于检索的完整文本（标题 + 内容）
     */
    public String toSearchableText() {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n");
        if (category != null) sb.append("分类：").append(category).append("\n");
        if (game != null) sb.append("游戏：").append(game).append("\n");
        sb.append(content);
        return sb.toString();
    }

    /**
     * 生成用于RAG上下文的格式化文本
     */
    public String toContextText() {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(game).append("·").append(category).append("】").append(title).append("\n");
        sb.append(content).append("\n");
        return sb.toString();
    }
}
