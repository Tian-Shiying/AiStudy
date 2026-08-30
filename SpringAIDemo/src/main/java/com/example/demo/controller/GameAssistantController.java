package com.example.demo.controller;

import com.example.demo.model.common.AssistantChatMessage;
import com.example.demo.service.common.AssistantPromptBuilder;
import com.example.demo.service.game.GameAssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RPG 游戏智能助手控制器
 * 提供游戏攻略问答和对话生成服务
 * 
 * @author Lenovo
 */
@RestController
@RequestMapping("/game-assistant")
@RequiredArgsConstructor
public class GameAssistantController {
    
    private final GameAssistantService gameAssistantService;
    
    /**
     * 攻略问答 - 同步调用
     * 
     * @param game 游戏名称
     * @param question 玩家问题
     * @return 包含攻略的响应
     */
    @GetMapping("/guide")
    public Map<String, Object> askGuide(
            @RequestParam(value = "game", required = false, defaultValue = "") String game,
            @RequestParam(value = "question", defaultValue = "怎么玩好这款游戏？") String question,
            @RequestParam(value = "history", required = false) String historyJson) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            List<AssistantChatMessage> history = AssistantPromptBuilder.parseHistory(historyJson);
            String response = gameAssistantService.askGameGuide(game, question, history);
            
            result.put("success", true);
            result.put("data", Map.of(
                "content", response,
                "gameName", game.isEmpty() ? "通用 RPG" : game,
                "question", question,
                "responseType", "guide"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "攻略查询失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        
        return result;
    }
    
    /**
     * 攻略问答 - 流式响应
     * 
     * @param game 游戏名称
     * @param question 玩家问题
     * @return 流式响应
     */
    @GetMapping("/guide/stream")
    public Flux<ChatResponse> askGuideStream(
            @RequestParam(value = "game", required = false, defaultValue = "") String game,
            @RequestParam(value = "question", defaultValue = "怎么玩好这款游戏？") String question,
            @RequestParam(value = "history", required = false) String historyJson) {
        
        List<AssistantChatMessage> history = AssistantPromptBuilder.parseHistory(historyJson);
        return gameAssistantService.askGameGuideStream(game, question, history);
    }
    
    /**
     * 对话生成 - 同步调用
     * 
     * @param scenario 场景类型
     * @param style 对话风格
     * @param input 玩家输入
     * @return 包含 NPC 对话的响应
     */
    @PostMapping("/dialogue")
    public Map<String, Object> generateDialogue(
            @RequestParam(value = "scenario", defaultValue = "CASUAL_CHAT") String scenario,
            @RequestParam(value = "style", defaultValue = "FRIENDLY") String style,
            @RequestBody Map<String, String> requestBody) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 从请求体中获取输入，如果有的话
            String input = requestBody.getOrDefault("input", "你好");
            
            String response = gameAssistantService.generateGameDialogue(scenario, style, input);
            
            result.put("success", true);
            result.put("data", Map.of(
                "content", response,
                "scenario", scenario,
                "style", style,
                "responseType", "dialogue"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "对话生成失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        
        return result;
    }
    
    /**
     * 对话生成 - GET 方式（简化版，适合快速测试）
     * 
     * @param scenario 场景类型
     * @param style 对话风格
     * @param input 玩家输入
     * @return 包含 NPC 对话的响应
     */
    @GetMapping("/dialogue")
    public Map<String, Object> generateDialogueGet(
            @RequestParam(value = "scenario", required = false, defaultValue = "CASUAL_CHAT") String scenario,
            @RequestParam(value = "style", required = false, defaultValue = "FRIENDLY") String style,
            @RequestParam(value = "input", required = false, defaultValue = "你好") String input) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            String response = gameAssistantService.generateGameDialogue(scenario, style, input);
            
            result.put("success", true);
            result.put("data", Map.of(
                "content", response,
                "scenario", scenario,
                "style", style,
                "input", input,
                "responseType", "dialogue"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "对话生成失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        
        return result;
    }
    
    /**
     * 对话生成 - 流式响应
     * 
     * @param scenario 场景类型
     * @param style 对话风格
     * @param input 玩家输入
     * @return 流式响应
     */
    @PostMapping("/dialogue/stream")
    public Flux<ChatResponse> generateDialogueStream(
            @RequestParam(value = "scenario", defaultValue = "CASUAL_CHAT") String scenario,
            @RequestParam(value = "style", defaultValue = "FRIENDLY") String style,
            @RequestBody Map<String, String> requestBody) {
        
        String input = requestBody.getOrDefault("input", "你好");
        return gameAssistantService.generateGameDialogueStream(scenario, style, input);
    }
    
    /**
     * 对话生成 - 流式响应（GET 方式）
     * 
     * @param scenario 场景类型
     * @param style 对话风格
     * @param input 玩家输入
     * @return 流式响应
     */
    @GetMapping("/dialogue/stream")
    public Flux<ChatResponse> generateDialogueStreamGet(
            @RequestParam(value = "scenario", defaultValue = "CASUAL_CHAT") String scenario,
            @RequestParam(value = "style", defaultValue = "FRIENDLY") String style,
            @RequestParam(value = "input", defaultValue = "你好") String input) {
        
        return gameAssistantService.generateGameDialogueStream(scenario, style, input);
    }
    
    /**
     * 装备推荐
     */
    @PostMapping("/equipment")
    public Map<String, Object> recommendEquipment(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String response = gameAssistantService.recommendEquipment(
                request.getOrDefault("gameName", ""),
                request.getOrDefault("profession", ""),
                request.getOrDefault("level", ""),
                request.getOrDefault("budget", ""),
                request.getOrDefault("specialNeeds", "")
            );
            
            result.put("success", true);
            result.put("data", Map.of(
                "content", response,
                "type", "equipment_recommendation"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "装备推荐失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        return result;
    }
    
    /**
     * 角色Build建议
     */
    @PostMapping("/build")
    public Map<String, Object> suggestBuild(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String response = gameAssistantService.suggestBuild(
                request.getOrDefault("gameName", ""),
                request.getOrDefault("profession", ""),
                request.getOrDefault("playstyle", ""),
                request.getOrDefault("difficulty", "")
            );
            
            result.put("success", true);
            result.put("data", Map.of(
                "content", response,
                "type", "build_suggestion"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "Build建议失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        return result;
    }
    
    /**
     * 副本攻略
     */
    @PostMapping("/dungeon")
    public Map<String, Object> getDungeonGuide(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String response = gameAssistantService.getDungeonGuide(
                request.getOrDefault("gameName", ""),
                request.getOrDefault("dungeonName", ""),
                request.getOrDefault("teamComp", ""),
                request.getOrDefault("difficulty", "")
            );
            
            result.put("success", true);
            result.put("data", Map.of(
                "content", response,
                "type", "dungeon_guide"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "副本攻略失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        return result;
    }
    
    /**
     * 新手引导
     */
    @PostMapping("/beginner")
    public Map<String, Object> getBeginnerGuide(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String response = gameAssistantService.getBeginnerGuide(
                request.getOrDefault("gameName", ""),
                request.getOrDefault("playerBackground", ""),
                request.getOrDefault("focusArea", "")
            );
            
            result.put("success", true);
            result.put("data", Map.of(
                "content", response,
                "type", "beginner_guide"
            ));
            result.put("timestamp", Instant.now().toEpochMilli());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "新手引导失败：" + e.getMessage());
            result.put("timestamp", Instant.now().toEpochMilli());
        }
        return result;
    }
}
