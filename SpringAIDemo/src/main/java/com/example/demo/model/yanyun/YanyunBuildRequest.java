package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 燕云 Build 推荐请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YanyunBuildRequest {

    /** 武器类型 */
    private String weaponType;

    /** 门派/流派 */
    private String faction;

    /** 场景：PVE/PVP/通用 */
    private String scene;
}
