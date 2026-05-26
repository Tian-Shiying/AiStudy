package com.example.demo.model.yanyun;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 装备对比结果
 */
@Data
@Builder
public class EquipmentComparison {

    /** 左侧装备 */
    private YanyunEquipment left;

    /** 右侧装备 */
    private YanyunEquipment right;

    /** 左侧综合评分 */
    private int leftScore;

    /** 右侧综合评分 */
    private int rightScore;

    /** 评分差异 (正数=左侧强) */
    private int scoreDiff;

    /** 基础属性对比：属性名 -> [左值, 右值, 差异] */
    private Map<String, int[]> baseStatComparison;

    /** 左侧独有属性 */
    private List<String> leftOnlyStats;

    /** 右侧独有属性 */
    private List<String> rightOnlyStats;

    /** 对比结论 */
    private String verdict;

    /** 优势项说明 */
    private List<String> advantages;
}
