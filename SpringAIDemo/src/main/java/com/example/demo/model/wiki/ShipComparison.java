package com.example.demo.model.wiki;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 舰船对比结果
 */
@Data
@Builder
public class ShipComparison {

    private ShipInfo left;
    private ShipInfo right;

    /** 稀有度差异 */
    private String rarityVerdict;

    /** 类型差异 */
    private String typeVerdict;

    /** 定位差异 */
    private String roleVerdict;

    /** 获取方式差异 */
    private String obtainVerdict;

    /** 技能数量对比 */
    private int leftSkillCount;
    private int rightSkillCount;

    /** 综合结论 */
    private String verdict;

    /** 优势项列表 */
    private List<String> leftAdvantages;
    private List<String> rightAdvantages;
}
