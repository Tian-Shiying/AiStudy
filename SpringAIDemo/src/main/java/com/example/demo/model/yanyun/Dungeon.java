package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 燕云十六声 - 副本/镇守/侠境
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dungeon {

    /** 副本名称 */
    private String name;

    /** 类型：侠境、试剑、镇守、野外首领 */
    private String type;

    /** 难度：简单、普通、困难、噩梦 */
    private String difficulty;

    /** 等级要求 */
    private Integer levelRequirement;

    /** 推荐战力/造诣 */
    private String recommendedPower;

    /** 副本简介 */
    private String description;

    /** Boss 名称列表 */
    private List<String> bosses;

    /** 核心机制要点 */
    private List<String> mechanics;

    /** 掉落奖励 */
    private List<String> rewards;

    /** 攻略要点 */
    private List<String> strategy;

    /** WIKI 链接 */
    private String wikiUrl;

    public String toDocumentText() {
        StringBuilder sb = new StringBuilder();
        sb.append("【副本】").append(name).append("\n");
        sb.append("类型：").append(type).append("\n");
        sb.append("难度：").append(difficulty).append("\n");
        if (levelRequirement != null) {
            sb.append("等级要求：").append(levelRequirement).append("级\n");
        }
        if (recommendedPower != null && !recommendedPower.isBlank()) {
            sb.append("推荐战力：").append(recommendedPower).append("\n");
        }
        sb.append("简介：").append(description).append("\n");
        if (bosses != null && !bosses.isEmpty()) {
            sb.append("Boss：").append(String.join("、", bosses)).append("\n");
        }
        if (mechanics != null && !mechanics.isEmpty()) {
            sb.append("核心机制：\n");
            for (String m : mechanics) {
                sb.append("  - ").append(m).append("\n");
            }
        }
        if (strategy != null && !strategy.isEmpty()) {
            sb.append("攻略要点：\n");
            for (String s : strategy) {
                sb.append("  - ").append(s).append("\n");
            }
        }
        if (rewards != null && !rewards.isEmpty()) {
            sb.append("掉落奖励：").append(String.join("、", rewards)).append("\n");
        }
        return sb.toString();
    }
}
