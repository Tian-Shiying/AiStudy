package com.example.demo.controller;

import com.example.demo.model.wuthering.EchoRecommendation;
import com.example.demo.model.wuthering.TeamRecommendation;
import com.example.demo.service.wuthering.EchoRecommendService;
import com.example.demo.service.wuthering.TeamBuildService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * 鸣潮助手功能扩展控制器
 * 3人配队推荐、声骸/武器推荐
 */
@RestController
@RequestMapping("/wuthering")
@RequiredArgsConstructor
public class WutheringFeatureController {

    private final TeamBuildService teamBuildService;
    private final EchoRecommendService echoRecommendService;

    /**
     * 3人配队推荐
     * GET /wuthering/team-recommend?scene=general
     * scene: general(通用推图) | abyss(深境逆境) | boss(BOSS战) | explore(大世界探索)
     */
    @GetMapping("/team-recommend")
    public Map<String, Object> recommendTeam(
            @RequestParam(defaultValue = "general") String scene) {
        TeamRecommendation result = teamBuildService.recommend(scene);
        if (result == null) {
            return error("推荐失败");
        }
        return success(result);
    }

    /**
     * 声骸+武器推荐
     * GET /wuthering/echo-recommend?resonator=忌炎
     */
    @GetMapping("/echo-recommend")
    public Map<String, Object> recommendEcho(
            @RequestParam String resonator) {
        EchoRecommendation result = echoRecommendService.recommend(resonator);
        if (result == null) {
            return error("角色未找到");
        }
        return success(result);
    }

    // ===== Response helpers =====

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
