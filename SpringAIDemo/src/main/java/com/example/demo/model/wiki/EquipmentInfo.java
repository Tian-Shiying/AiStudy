package com.example.demo.model.wiki;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 装备信息数据模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentInfo {

    /** 装备名称 */
    private String name;

    /** 装备类型 */
    private EquipmentType type;

    /** 适用舰种 */
    private List<String> applicableShipTypes;

    /** 主属性简述（如：炮击+25，装填+10） */
    private String mainStats;

    /** 获取方式 */
    private String obtainMethod;

    /** 推荐等级（T0/T1/T2/T3） */
    private String tier;

    /** 装备图片URL */
    private String imageUrl;

    /** 装备详情页URL */
    private String wikiUrl;
}
