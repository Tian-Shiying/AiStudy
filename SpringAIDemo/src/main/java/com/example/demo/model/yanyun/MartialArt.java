package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 燕云十六声 - 武学（招式/技能）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MartialArt {

    /** 武学名称，如 "九曲惊神枪" */
    private String name;

    /** 武器类型：枪、剑、双刀、伞、绳镖、陌刀、扇子、拳 */
    private String weaponType;

    /** 门派/流派，如 "天泉"、"醉花阴"、"孤云" */
    private String faction;

    /** 武学简介 */
    private String description;

    /** 招式列表 */
    private List<String> moves;

    /** 获取途径 */
    private String acquisition;

    /** 上手难度：简单、中等、困难 */
    private String difficulty;

    /** 适合场景：PVE、PVP、通用 */
    private String suitFor;

    /** WIKI 链接 */
    private String wikiUrl;

    /**
     * 转换为 RAG 文档文本
     */
    public String toDocumentText() {
        StringBuilder sb = new StringBuilder();
        sb.append("【武学】").append(name).append("\n");
        sb.append("武器类型：").append(weaponType).append("\n");
        sb.append("门派/流派：").append(faction).append("\n");
        sb.append("上手难度：").append(difficulty).append("\n");
        sb.append("适合场景：").append(suitFor).append("\n");
        sb.append("简介：").append(description).append("\n");
        if (moves != null && !moves.isEmpty()) {
            sb.append("招式：").append(String.join("、", moves)).append("\n");
        }
        sb.append("获取途径：").append(acquisition).append("\n");
        return sb.toString();
    }
}
