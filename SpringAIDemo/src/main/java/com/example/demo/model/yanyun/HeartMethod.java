package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 燕云十六声 - 心法
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeartMethod {

    /** 心法名称 */
    private String name;

    /** 类型：进攻、防御、辅助、通用 */
    private String type;

    /** 稀有度：普通、稀有、珍贵 */
    private String rarity;

    /** 心法效果描述 */
    private String description;

    /** 各重效果（如第一重、第二重...） */
    private List<String> effects;

    /** 获取途径 */
    private String acquisition;

    /** 推荐搭配武学 */
    private List<String> recommendedMartialArts;

    /** WIKI 链接 */
    private String wikiUrl;

    /**
     * 转换为 RAG 文档文本
     */
    public String toDocumentText() {
        StringBuilder sb = new StringBuilder();
        sb.append("【心法】").append(name).append("\n");
        sb.append("类型：").append(type).append("\n");
        sb.append("稀有度：").append(rarity).append("\n");
        sb.append("效果：").append(description).append("\n");
        if (effects != null && !effects.isEmpty()) {
            for (int i = 0; i < effects.size(); i++) {
                sb.append("第").append(i + 1).append("重：").append(effects.get(i)).append("\n");
            }
        }
        sb.append("获取途径：").append(acquisition).append("\n");
        if (recommendedMartialArts != null && !recommendedMartialArts.isEmpty()) {
            sb.append("推荐搭配：").append(String.join("、", recommendedMartialArts)).append("\n");
        }
        return sb.toString();
    }
}
