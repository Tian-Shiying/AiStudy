package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 燕云十六声 - 奇遇/万事知/侠迹
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Quest {

    /** 任务名称 */
    private String name;

    /** 类型：奇遇、万事知、侠迹 */
    private String type;

    /** 所属地图/区域 */
    private String location;

    /** 触发条件 */
    private String trigger;

    /** 任务步骤 */
    private List<String> steps;

    /** 奖励 */
    private List<String> rewards;

    /** 任务描述 */
    private String description;

    /** WIKI 链接 */
    private String wikiUrl;

    public String toDocumentText() {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(type).append("】").append(name).append("\n");
        sb.append("地点：").append(location).append("\n");
        sb.append("触发：").append(trigger).append("\n");
        if (description != null && !description.isBlank()) {
            sb.append("简介：").append(description).append("\n");
        }
        if (steps != null && !steps.isEmpty()) {
            sb.append("步骤：\n");
            for (int i = 0; i < steps.size(); i++) {
                sb.append("  ").append(i + 1).append(". ").append(steps.get(i)).append("\n");
            }
        }
        if (rewards != null && !rewards.isEmpty()) {
            sb.append("奖励：").append(String.join("、", rewards)).append("\n");
        }
        return sb.toString();
    }
}
