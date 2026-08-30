package com.example.demo.model.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 统一的知识库文档模型
 * 用于各游戏助手的 RAG 知识库索引与检索
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeDocument {

    /** 文档唯一ID */
    private String id;

    /** 所属游戏 */
    private String game;

    /** 文档分类 */
    private String category;

    /** 文档标题 */
    private String title;

    /** 文档内容 */
    private String content;

    /** 额外元数据 */
    private Map<String, String> metadata;

    /** 文档权重，用于排序加权 */
    @Builder.Default
    private double weight = 1.0;

    /**
     * 生成用于检索的文本（标题 + 内容）
     */
    public String toSearchableText() {
        StringBuilder sb = new StringBuilder();
        if (title != null && !title.isBlank()) {
            sb.append(title).append("\n");
        }
        if (content != null && !content.isBlank()) {
            sb.append(content);
        }
        return sb.toString();
    }

    /**
     * 生成用于 Prompt 上下文展示的文本
     */
    public String toContextText() {
        StringBuilder sb = new StringBuilder();
        if (title != null && !title.isBlank()) {
            sb.append("【").append(title).append("】\n");
        }
        if (content != null && !content.isBlank()) {
            sb.append(content);
        }
        return sb.toString();
    }
}
