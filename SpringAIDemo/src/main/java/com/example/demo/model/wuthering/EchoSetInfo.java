package com.example.demo.model.wuthering;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 鸣潮声骸套装 / 武器 信息数据模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EchoSetInfo {

    /** 名称 */
    private String name;

    /** 类型（声骸套装 / 武器） */
    private EchoType type;

    /** 适用属性 */
    private Element element;

    /** 适合定位列表 */
    private List<Role> suitRoles;

    /** 主属性/效果简述 */
    private String mainStats;

    /** 套装效果 / 武器特效 */
    private String setBonus;

    /** 获取方式 */
    private String obtainMethod;

    /** 推荐等级（T0/T1/T2） */
    private String tier;

    /** WIKI详情页URL */
    private String wikiUrl;
}
