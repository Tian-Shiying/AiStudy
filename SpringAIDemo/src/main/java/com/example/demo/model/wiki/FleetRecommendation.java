package com.example.demo.model.wiki;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 舰队编成推荐结果
 */
@Data
@Builder
public class FleetRecommendation {

    /** 推荐名称 */
    private String name;

    /** 适用场景 */
    private String scene;

    /** 场景说明 */
    private String sceneDesc;

    /** 前排舰船 */
    private List<ShipInfo> frontLine;

    /** 后排舰船 */
    private List<ShipInfo> backLine;

    /** 装备推荐摘要 */
    private List<String> equipmentTips;

    /** 编成思路 */
    private String strategy;
}
