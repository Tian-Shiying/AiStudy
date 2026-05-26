package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 燕云十六声 - 装备
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YanyunEquipment {

    /** 装备名称 */
    private String name;

    /** 部位：武器、头饰、上衣、护腕、腰带、下装、靴子、饰品 */
    private String slot;

    /** 套装名称 */
    private String setName;

    /** 品质：白色、绿色、蓝色、紫色、金色 */
    private String rarity;

    /** 装备等级要求 */
    private Integer levelRequirement;

    /** 基础属性，如 {"攻击力": 100, "气血": 500} */
    private Map<String, Integer> baseStats;

    /** 附加属性/词条 */
    private Map<String, String> bonusStats;

    /** 套装效果 */
    private String setEffect;

    /** 获取途径 */
    private String acquisition;

    /** 适用流派 */
    private String suitFaction;

    /** WIKI 链接 */
    private String wikiUrl;

    /**
     * 转换为 RAG 文档文本
     */
    public String toDocumentText() {
        StringBuilder sb = new StringBuilder();
        sb.append("【装备】").append(name).append("\n");
        sb.append("部位：").append(slot).append("\n");
        sb.append("品质：").append(rarity).append("\n");
        if (setName != null && !setName.isEmpty()) {
            sb.append("套装：").append(setName).append("\n");
        }
        if (levelRequirement != null) {
            sb.append("等级要求：").append(levelRequirement).append("\n");
        }
        if (baseStats != null && !baseStats.isEmpty()) {
            sb.append("基础属性：");
            baseStats.forEach((k, v) -> sb.append(k).append("+").append(v).append(" "));
            sb.append("\n");
        }
        if (bonusStats != null && !bonusStats.isEmpty()) {
            sb.append("附加属性：");
            bonusStats.forEach((k, v) -> sb.append(k).append(":").append(v).append(" "));
            sb.append("\n");
        }
        if (setEffect != null && !setEffect.isEmpty()) {
            sb.append("套装效果：").append(setEffect).append("\n");
        }
        if (suitFaction != null && !suitFaction.isEmpty()) {
            sb.append("适用流派：").append(suitFaction).append("\n");
        }
        sb.append("获取途径：").append(acquisition).append("\n");
        return sb.toString();
    }
}
