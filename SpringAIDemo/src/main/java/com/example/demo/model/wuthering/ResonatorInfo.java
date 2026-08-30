package com.example.demo.model.wuthering;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 鸣潮共鸣者（角色）信息数据模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResonatorInfo {

    /** 角色名称 */
    private String name;

    /** 属性 */
    private Element element;

    /** 武器类型 */
    private WeaponType weaponType;

    /** 定位 */
    private Role role;

    /** 星级（5 / 4） */
    private int rarity;

    /** 技能简述 */
    private String skillDesc;

    /** 定位描述 */
    private String roleDesc;

    /** 获取方式 */
    private String obtainMethod;

    /** 是否限定角色 */
    private boolean limited;

    /** 角色图片URL */
    private String imageUrl;

    /** WIKI详情页URL */
    private String wikiUrl;
}
