package com.example.demo.controller;

import com.example.demo.model.yanyun.BuildRecommendation;
import com.example.demo.model.yanyun.YanyunBuildRequest;
import com.example.demo.service.yanyun.YanyunBuildService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Build 搭配推荐控制器
 */
@RestController
@RequestMapping("/yanyun")
@RequiredArgsConstructor
public class YanyunBuildController {

    private final YanyunBuildService buildService;

    /**
     * 智能推荐 Build
     */
    @GetMapping("/build/recommend")
    public Map<String, Object> recommendBuild(
            @RequestParam(value = "weaponType", required = false) String weaponType,
            @RequestParam(value = "faction", required = false) String faction,
            @RequestParam(value = "scene", required = false, defaultValue = "通用") String scene) {

        YanyunBuildRequest request = YanyunBuildRequest.builder()
                .weaponType(weaponType)
                .faction(faction)
                .scene(scene)
                .build();
        BuildRecommendation data = buildService.recommend(request);
        if (data == null) {
            return error("未找到匹配的 Build 搭配，请尝试其他条件");
        }
        return success(Map.of(
                "recommendation", data,
                "weaponType", weaponType != null ? weaponType : "不限",
                "faction", faction != null ? faction : "不限",
                "scene", scene
        ));
    }

    /**
     * 预设 Build 列表
     */
    @GetMapping("/build/presets")
    public Map<String, Object> listPresetBuilds() {
        List<BuildRecommendation> builds = buildService.listPresetBuilds();
        return success(Map.of(
                "list", builds,
                "total", builds.size()
        ));
    }

    // ========== 响应辅助方法 ==========

    private Map<String, Object> success() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }

    private Map<String, Object> success(Object data) {
        Map<String, Object> result = success();
        result.put("data", data);
        return result;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("error", message);
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }
}
