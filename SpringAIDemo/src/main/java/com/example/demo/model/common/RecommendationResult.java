package com.example.demo.model.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 通用推荐结果模型
 * 用于各游戏助手的队伍/Build/装备推荐功能
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResult {

    /** 推荐名称 */
    private String name;

    /** 场景标识 */
    private String scene;

    /** 场景描述 */
    private String sceneDesc;

    /** 推荐核心项列表（如队伍成员、Build 核心等） */
    private List<?> coreItems;

    /** 辅助/替补项列表 */
    private List<?> supportItems;

    /** 推荐建议/小贴士 */
    private List<String> tips;

    /** 策略说明 */
    private String strategy;

    /** 综合评分（可选） */
    private Double overallScore;

    /** 额外维度信息（如元素共鸣、武器共鸣等） */
    private Map<String, Object> extra;
}
