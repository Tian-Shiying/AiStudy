package com.example.demo.model.wiki;

import lombok.Data;

/**
 * 舰船查询条件
 */
@Data
public class ShipQuery {

    /** 关键字搜索（名称模糊匹配） */
    private String keyword;

    /** 舰种筛选 */
    private ShipType type;

    /** 阵营筛选 */
    private ShipFaction faction;

    /** 稀有度筛选 */
    private ShipRarity rarity;

    /** 是否只显示可建造 */
    private Boolean buildable;

    /** 排序字段：name/rarity/type */
    private String sortBy = "rarity";
}
