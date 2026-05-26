package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 燕云十六声 - 奇术/轻功/特殊技能
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Skill {

    /** 奇术名称 */
    private String name;

    /** 类型：轻功、奇术、生活 */
    private String type;

    /** 功能分类：位移、控制、伤害、辅助、探索 */
    private String category;

    /** 效果描述 */
    private String description;

    /** 详细效果 */
    private String effect;

    /** 获取途径 */
    private String acquisition;

    /** 冷却时间 */
    private String cooldown;

    /** 消耗（内力/体力等） */
    private String cost;

    /** WIKI 链接 */
    private String wikiUrl;

    public String toDocumentText() {
        StringBuilder sb = new StringBuilder();
        sb.append("【奇术】").append(name).append("\n");
        sb.append("类型：").append(type).append("\n");
        sb.append("功能：").append(category).append("\n");
        sb.append("效果：").append(description).append("\n");
        if (effect != null && !effect.isBlank()) {
            sb.append("详细：").append(effect).append("\n");
        }
        if (cooldown != null && !cooldown.isBlank()) {
            sb.append("冷却：").append(cooldown).append("\n");
        }
        if (cost != null && !cost.isBlank()) {
            sb.append("消耗：").append(cost).append("\n");
        }
        sb.append("获取途径：").append(acquisition).append("\n");
        return sb.toString();
    }
}
