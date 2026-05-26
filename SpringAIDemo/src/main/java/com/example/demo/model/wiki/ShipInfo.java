package com.example.demo.model.wiki;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 舰船信息数据模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipInfo {

    /** 舰船名称 */
    private String name;

    /** 舰种 */
    private ShipType type;

    /** 阵营 */
    private ShipFaction faction;

    /** 稀有度 */
    private ShipRarity rarity;

    /** 获取方式（如：建造、活动、打捞、科研等） */
    private String obtainMethod;

    /** 技能名称列表 */
    private List<String> skills;

    /** 技能效果简述 */
    private String skillDesc;

    /** 推荐定位（如：主力输出、辅助、承伤、奶船等） */
    private String role;

    /** 画师 */
    private String artist;

    /** CV */
    private String cv;

    /** 是否可以改造 */
    private boolean retrofittable;

    /** 是否是科研船 */
    private boolean research;

    /** 是否是META船 */
    private boolean meta;

    /** 是否是联动船 */
    private boolean collab;

    /** 舰船图片URL（BWIKI） */
    private String imageUrl;

    /** 舰船详情页URL */
    private String wikiUrl;
}
