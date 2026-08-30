package com.example.demo.service.common;

import java.util.List;

/**
 * 基于场景的推荐引擎通用接口
 * 各游戏助手的队伍/Build/装备推荐服务可实现此接口，统一接入推荐框架
 *
 * @param <TRequest> 推荐请求类型
 * @param <TResult>  推荐结果类型
 */
public interface SceneBasedRecommendationEngine<TRequest, TResult> {

    /**
     * 根据请求推荐结果
     *
     * @param request 推荐请求
     * @return 推荐结果
     */
    TResult recommend(TRequest request);

    /**
     * 获取支持的推荐场景列表
     *
     * @return 场景标识列表
     */
    List<String> getSupportedScenes();

    /**
     * 判断当前引擎是否支持指定场景
     *
     * @param scene 场景标识
     * @return 是否支持
     */
    default boolean supports(String scene) {
        return scene != null && getSupportedScenes().contains(scene.toLowerCase());
    }
}
