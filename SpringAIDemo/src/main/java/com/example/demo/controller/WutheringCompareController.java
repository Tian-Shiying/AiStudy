package com.example.demo.controller;

import com.example.demo.model.common.ComparisonResult;
import com.example.demo.service.wuthering.WutheringCompareService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 鸣潮对比控制器
 * 提供角色对比、声骸/武器对比接口
 */
@RestController
@RequestMapping("/wuthering")
@RequiredArgsConstructor
public class WutheringCompareController {

    private final WutheringCompareService compareService;

    /**
     * 角色对比
     */
    @GetMapping("/compare/resonators")
    public Map<String, Object> compareResonators(
            @RequestParam String left,
            @RequestParam String right) {
        ComparisonResult result = compareService.compareResonators(left, right);
        return buildResponse(result, "resonator");
    }

    /**
     * 声骸/武器对比
     */
    @GetMapping("/compare/echoes")
    public Map<String, Object> compareEchoes(
            @RequestParam String left,
            @RequestParam String right) {
        ComparisonResult result = compareService.compareEchoes(left, right);
        return buildResponse(result, "echo");
    }

    /**
     * 获取所有可用于对比的实体名称
     */
    @GetMapping("/compare/options")
    public Map<String, Object> listCompareOptions() {
        return success(Map.of(
                "resonators", compareService.listResonatorNames(),
                "echoes", compareService.listEchoNames()
        ));
    }

    private Map<String, Object> buildResponse(ComparisonResult result, String type) {
        if (result == null) {
            return error("找不到指定的对比对象");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("type", type);
        data.put("left", result.getLeft());
        data.put("right", result.getRight());
        data.put("verdict", result.getVerdict());
        data.put("leftAdvantages", result.getLeftAdvantages());
        data.put("rightAdvantages", result.getRightAdvantages());
        data.put("dimensionVerdicts", result.getDimensionVerdicts());
        if (result.getLeftScore() != null) data.put("leftScore", result.getLeftScore());
        if (result.getRightScore() != null) data.put("rightScore", result.getRightScore());
        return success(data);
    }

    private Map<String, Object> success(Object data) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", data);
        result.put("timestamp", Instant.now().toEpochMilli());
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
