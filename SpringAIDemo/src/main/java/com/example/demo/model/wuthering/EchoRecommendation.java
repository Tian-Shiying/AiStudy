package com.example.demo.model.wuthering;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 鸣潮声骸+武器推荐结果
 */
@Data
@Builder
public class EchoRecommendation {

    /** 目标角色 */
    private ResonatorInfo target;

    /** 推荐声骸套装 */
    private List<EchoSetInfo> echoSets;

    /** 推荐武器 */
    private List<EchoSetInfo> weapons;

    /** 声骸搭配思路 */
    private String echoStrategy;

    /** 主词条优先级 */
    private String mainStatPriority;

    /** 副词条优先级 */
    private String subStatPriority;
}
