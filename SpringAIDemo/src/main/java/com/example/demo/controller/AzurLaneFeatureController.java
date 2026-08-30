package com.example.demo.controller;

import com.example.demo.model.wiki.*;
import com.example.demo.model.wiki.EquipmentComparison;
import com.example.demo.model.wiki.ShipComparison;
import com.example.demo.service.azurlane.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 碧蓝航线助手功能扩展控制器
 * 舰船对比器、舰队编成推荐、装备推荐
 */
@RestController
@RequestMapping("/azur-lane")
@RequiredArgsConstructor
public class AzurLaneFeatureController {

    private final AzurLaneCompareService compareService;
    private final EquipmentCompareService equipmentCompareService;
    private final FleetBuildService fleetBuildService;
    private final EquipmentRecommendService equipRecommendService;
    private final AzurLanePlanningService planningService;

    /**
     * 舰船对比
     * GET /azur-lane/compare?left=企业&right=埃塞克斯
     */
    @GetMapping("/compare")
    public Map<String, Object> compareShips(
            @RequestParam String left,
            @RequestParam String right) {
        ShipComparison result = compareService.compare(left, right);
        if (result == null) {
            return error("舰船未找到");
        }
        return success(result);
    }

    /**
     * 舰队编成推荐
     * GET /azur-lane/fleet-recommend?scene=boss
     * scene: general(通用推图) | boss(BOSS战) | farming(低耗刷图) | exercise(演习) | sub(潜艇)
     */
    @GetMapping("/fleet-recommend")
    public Map<String, Object> recommendFleet(
            @RequestParam(defaultValue = "general") String scene) {
        FleetRecommendation result = fleetBuildService.recommend(scene);
        if (result == null) {
            return error("推荐失败");
        }
        return success(result);
    }

    /**
     * 装备推荐
     * GET /azur-lane/equip-recommend?ship=企业
     */
    @GetMapping("/equip-recommend")
    public Map<String, Object> recommendEquipment(
            @RequestParam String ship) {
        EquipmentRecommendation result = equipRecommendService.recommend(ship);
        if (result == null) {
            return error("舰船未找到");
        }
        return success(result);
    }

    /**
     * 装备对比
     * GET /azur-lane/compare/equipment?left=xxx&right=xxx
     */
    @GetMapping("/compare/equipment")
    public Map<String, Object> compareEquipment(
            @RequestParam String left,
            @RequestParam String right) {
        EquipmentComparison result = equipmentCompareService.compare(left, right);
        if (result == null) {
            return error("装备未找到");
        }
        return success(result);
    }

    /**
     * 科研船推荐
     * GET /azur-lane/research/recommend?limit=10
     */
    @GetMapping("/research/recommend")
    public Map<String, Object> recommendResearch(
            @RequestParam(defaultValue = "10") int limit) {
        List<AzurLanePlanningService.ResearchRecommend> result = planningService.recommendResearch(limit);
        return success(result);
    }

    /**
     * 建造推荐
     * GET /azur-lane/build/recommend?pool=heavy&limit=10
     */
    @GetMapping("/build/recommend")
    public Map<String, Object> recommendBuild(
            @RequestParam(defaultValue = "all") String pool,
            @RequestParam(defaultValue = "10") int limit) {
        List<AzurLanePlanningService.BuildRecommend> result = planningService.recommendBuild(pool, limit);
        return success(result);
    }

    // ===== Response helpers =====

    private Map<String, Object> success() {
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        return result;
    }

    private Map<String, Object> success(Object data) {
        Map<String, Object> result = success();
        result.put("data", data);
        return result;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", false);
        result.put("error", message);
        return result;
    }
}
