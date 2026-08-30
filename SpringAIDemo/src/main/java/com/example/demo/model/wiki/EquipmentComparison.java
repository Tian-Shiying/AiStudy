package com.example.demo.model.wiki;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 装备对比结果
 */
@Data
@Builder
public class EquipmentComparison {

    private EquipmentInfo left;
    private EquipmentInfo right;

    /** 类型差异 */
    private String typeVerdict;

    /** 属性差异 */
    private String statsVerdict;

    /** 适用舰种差异 */
    private String applicableVerdict;

    /** 获取方式差异 */
    private String obtainVerdict;

    /** 等级差异 */
    private String tierVerdict;

    /** 综合结论 */
    private String verdict;

    /** 优势项列表 */
    private List<String> leftAdvantages;
    private List<String> rightAdvantages;
}
