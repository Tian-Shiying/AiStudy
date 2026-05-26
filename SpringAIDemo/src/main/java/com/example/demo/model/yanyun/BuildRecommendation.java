package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Build 搭配推荐
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildRecommendation {

    /** 推荐名称 */
    private String name;

    /** 适用场景：PVE、PVP、通用 */
    private String scene;

    /** 核心武学 */
    private MartialArt coreMartialArt;

    /** 推荐心法组合（2-3个） */
    private List<HeartMethod> heartMethods;

    /** 推荐装备套装 */
    private List<YanyunEquipment> equipments;

    /** 搭配思路说明 */
    private String description;

    /** 战斗策略 */
    private String strategy;

    /** 上手难度 */
    private String difficulty;

    /** 核心词条/属性优先级 */
    private List<String> statPriority;

    /** 综合评分（0-100） */
    private Double overallScore;
}
