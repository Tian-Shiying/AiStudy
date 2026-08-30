package com.example.demo.model.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 通用对比结果模型
 * 用于各游戏助手的实体对比功能
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComparisonResult {

    /** 左侧实体（原始对象或 Map） */
    private Object left;

    /** 右侧实体（原始对象或 Map） */
    private Object right;

    /** 综合结论 */
    private String verdict;

    /** 左侧优势列表 */
    private List<String> leftAdvantages;

    /** 右侧优势列表 */
    private List<String> rightAdvantages;

    /** 各维度对比结论：维度名 -> 结论文本 */
    private Map<String, String> dimensionVerdicts;

    /** 左侧综合评分（可选） */
    private Integer leftScore;

    /** 右侧综合评分（可选） */
    private Integer rightScore;
}
