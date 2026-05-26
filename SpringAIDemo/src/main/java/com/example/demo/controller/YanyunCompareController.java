package com.example.demo.controller;

import com.example.demo.model.yanyun.EquipmentComparison;
import com.example.demo.service.yanyun.YanyunCompareService;
import com.example.demo.service.yanyun.YanyunDatabaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 燕云十六声 - 装备对比与评分 API
 */
@RestController
@RequestMapping("/yanyun")
@RequiredArgsConstructor
public class YanyunCompareController {

    private final YanyunCompareService compareService;
    private final YanyunDatabaseService databaseService;

    /**
     * 对比两件装备
     * GET /yanyun/compare?left=惊鸿剑&right=天泉枪
     */
    @GetMapping("/compare")
    public Map<String, Object> compareEquipment(
            @RequestParam String left,
            @RequestParam String right) {

        Map<String, Object> result = new HashMap<>();
        var compOpt = compareService.compareEquipment(left, right);

        if (compOpt.isPresent()) {
            result.put("success", true);
            result.put("data", compOpt.get());
        } else {
            result.put("success", false);
            result.put("error", "未找到指定装备，请检查名称是否正确");
        }
        return result;
    }

    /**
     * 获取装备名称列表（用于下拉选择）
     * GET /yanyun/equipment-names
     */
    @GetMapping("/equipment-names")
    public Map<String, Object> listEquipmentNames() {
        Map<String, Object> result = new HashMap<>();
        List<String> names = compareService.listEquipmentNames();
        result.put("success", true);
        result.put("data", Map.of("names", names));
        return result;
    }

    /**
     * 获取单件装备评分
     * GET /yanyun/equipment-score?name=惊鸿剑
     */
    @GetMapping("/equipment-score")
    public Map<String, Object> getEquipmentScore(@RequestParam String name) {
        Map<String, Object> result = new HashMap<>();
        var equipOpt = databaseService.getEquipment(name);

        if (equipOpt.isPresent()) {
            int score = compareService.calculateScore(equipOpt.get());
            result.put("success", true);
            result.put("data", Map.of(
                    "name", name,
                    "score", score,
                    "rarity", equipOpt.get().getRarity()
            ));
        } else {
            result.put("success", false);
            result.put("error", "未找到装备：" + name);
        }
        return result;
    }
}
