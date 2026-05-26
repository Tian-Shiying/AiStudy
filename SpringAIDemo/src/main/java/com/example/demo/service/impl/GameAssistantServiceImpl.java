package com.example.demo.service.impl;

import com.example.demo.config.GameAssistantConfig;
import com.example.demo.service.GameAssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * RPG 游戏智能助手服务实现类
 * 使用 DeepSeek AI 模型提供游戏攻略和对话生成服务
 * 
 * @author Lenovo
 */
@Service
@RequiredArgsConstructor
public class GameAssistantServiceImpl implements GameAssistantService {
    
    private final DeepSeekChatModel chatModel;
    
    @Override
    public String askGameGuide(String gameName, String question) {
        // 构建攻略问答提示词
        String promptText = String.format(
            GameAssistantConfig.GUIDE_PROMPT_TEMPLATE,
            gameName != null && !gameName.isBlank() ? gameName : "未知游戏",
            question != null && !question.isBlank() ? question : "请描述你的问题"
        );
        
        // 调用 AI 模型
        return chatModel.call(promptText);
    }
    
    @Override
    public Flux<ChatResponse> askGameGuideStream(String gameName, String question) {
        // 构建攻略问答提示词
        String promptText = String.format(
            GameAssistantConfig.GUIDE_PROMPT_TEMPLATE,
            gameName != null && !gameName.isBlank() ? gameName : "未知游戏",
            question != null && !question.isBlank() ? question : "请描述你的问题"
        );
        
        // 创建 Prompt 并返回流式响应
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt);
    }
    
    @Override
    public String generateGameDialogue(String scenario, String style, String input) {
        // 解析场景类型和对话风格
        GameAssistantConfig.ScenarioType scenarioType = GameAssistantConfig.ScenarioType.fromValue(scenario);
        GameAssistantConfig.DialogueStyle dialogueStyle = GameAssistantConfig.DialogueStyle.fromValue(style);
        
        // 构建对话生成提示词
        String promptText = String.format(
            GameAssistantConfig.DIALOGUE_PROMPT_TEMPLATE,
            scenarioType.name() + "(" + scenarioType.getDescription() + ")",
            dialogueStyle.name() + "(" + dialogueStyle.getDescription() + ")",
            input != null && !input.isBlank() ? input : "你好"
        );
        
        // 调用 AI 模型
        return chatModel.call(promptText);
    }
    
    @Override
    public Flux<ChatResponse> generateGameDialogueStream(String scenario, String style, String input) {
        // 解析场景类型和对话风格
        GameAssistantConfig.ScenarioType scenarioType = GameAssistantConfig.ScenarioType.fromValue(scenario);
        GameAssistantConfig.DialogueStyle dialogueStyle = GameAssistantConfig.DialogueStyle.fromValue(style);
        
        // 构建对话生成提示词
        String promptText = String.format(
            GameAssistantConfig.DIALOGUE_PROMPT_TEMPLATE,
            scenarioType.name() + "(" + scenarioType.getDescription() + ")",
            dialogueStyle.name() + "(" + dialogueStyle.getDescription() + ")",
            input != null && !input.isBlank() ? input : "你好"
        );
        
        // 创建 Prompt 并返回流式响应
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt);
    }
    
    @Override
    public String recommendEquipment(String gameName, String profession, String level, String budget, String specialNeeds) {
        String promptText = String.format(
            GameAssistantConfig.EQUIPMENT_PROMPT_TEMPLATE,
            gameName != null && !gameName.isBlank() ? gameName : "未知游戏",
            profession != null && !profession.isBlank() ? profession : "未指定",
            level != null && !level.isBlank() ? level : "未指定",
            budget != null && !budget.isBlank() ? budget : "未指定",
            specialNeeds != null && !specialNeeds.isBlank() ? specialNeeds : "无特殊需求"
        );
        return chatModel.call(promptText);
    }
    
    @Override
    public String suggestBuild(String gameName, String profession, String playstyle, String difficulty) {
        String promptText = String.format(
            GameAssistantConfig.BUILD_PROMPT_TEMPLATE,
            gameName != null && !gameName.isBlank() ? gameName : "未知游戏",
            profession != null && !profession.isBlank() ? profession : "未指定",
            playstyle != null && !playstyle.isBlank() ? playstyle : "未指定",
            difficulty != null && !difficulty.isBlank() ? difficulty : "普通"
        );
        return chatModel.call(promptText);
    }
    
    @Override
    public String getDungeonGuide(String gameName, String dungeonName, String teamComp, String difficulty) {
        String promptText = String.format(
            GameAssistantConfig.DUNGEON_PROMPT_TEMPLATE,
            gameName != null && !gameName.isBlank() ? gameName : "未知游戏",
            dungeonName != null && !dungeonName.isBlank() ? dungeonName : "未指定",
            teamComp != null && !teamComp.isBlank() ? teamComp : "未指定",
            difficulty != null && !difficulty.isBlank() ? difficulty : "普通"
        );
        return chatModel.call(promptText);
    }
    
    @Override
    public String getBeginnerGuide(String gameName, String playerBackground, String focusArea) {
        String promptText = String.format(
            GameAssistantConfig.BEGINNER_GUIDE_TEMPLATE,
            gameName != null && !gameName.isBlank() ? gameName : "未知游戏",
            playerBackground != null && !playerBackground.isBlank() ? playerBackground : "新手玩家",
            focusArea != null && !focusArea.isBlank() ? focusArea : "全面入门"
        );
        return chatModel.call(promptText);
    }
}
