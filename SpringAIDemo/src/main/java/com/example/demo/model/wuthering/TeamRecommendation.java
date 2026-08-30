package com.example.demo.model.wuthering;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 鸣潮3人配队推荐结果
 */
@Data
@Builder
public class TeamRecommendation {

    /** 配队名称 */
    private String name;

    /** 适用场景 */
    private String scene;

    /** 场景说明 */
    private String sceneDesc;

    /** 3人队伍成员 */
    private List<ResonatorInfo> members;

    /** 主C */
    private ResonatorInfo mainDps;

    /** 副C/辅助 */
    private ResonatorInfo subDps;

    /** 治疗/辅助 */
    private ResonatorInfo support;

    /** 声骸建议 */
    private List<String> echoTips;

    /** 配队思路 */
    private String strategy;

    /** 属性共鸣说明 */
    private String elementResonance;

    /** 武器共鸣说明 */
    private String weaponResonance;
}
