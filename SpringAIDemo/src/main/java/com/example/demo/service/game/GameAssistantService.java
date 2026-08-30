package com.example.demo.service.game;

import com.example.demo.config.GameAssistantConfig;
import com.example.demo.model.common.AssistantChatMessage;
import com.example.demo.service.common.AssistantPromptBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.List;

/**
 * RPG 游戏智能助手服务
 * 使用 DeepSeek AI 模型提供游戏攻略和对话生成服务
 * 支持 RAG 知识库增强与多轮对话历史
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameAssistantService {

    private final DeepSeekChatModel chatModel;
    private final MultiGameRagService ragService;

    public String askGameGuide(String gameName, String question) {
        return askGameGuide(gameName, question, Collections.emptyList());
    }

    public String askGameGuide(String gameName, String question, List<AssistantChatMessage> history) {
        String context = ragService.retrieveContext(gameName, question);
        String historyContext = AssistantPromptBuilder.buildHistoryContext(history);
        String safeGameName = gameName != null && !gameName.isBlank() ? gameName : "未知游戏";
        String safeQuestion = question != null && !question.isBlank() ? question : "请描述你的问题";

        String promptText;
        if (context != null && !context.isBlank()) {
            promptText = String.format(
                GameAssistantConfig.RAG_GUIDE_PROMPT_TEMPLATE,
                safeGameName,
                safeQuestion,
                historyContext,
                context
            );
            log.info("[GameAssistant] 使用 RAG 增强回答: game=[{}]", gameName);
        } else {
            promptText = String.format(
                GameAssistantConfig.GUIDE_PROMPT_TEMPLATE,
                safeGameName,
                safeQuestion,
                historyContext
            );
        }
        return chatModel.call(promptText);
    }

    public Flux<ChatResponse> askGameGuideStream(String gameName, String question) {
        return askGameGuideStream(gameName, question, Collections.emptyList());
    }

    public Flux<ChatResponse> askGameGuideStream(String gameName, String question, List<AssistantChatMessage> history) {
        String context = ragService.retrieveContext(gameName, question);
        String historyContext = AssistantPromptBuilder.buildHistoryContext(history);
        String safeGameName = gameName != null && !gameName.isBlank() ? gameName : "未知游戏";
        String safeQuestion = question != null && !question.isBlank() ? question : "请描述你的问题";

        String promptText;
        if (context != null && !context.isBlank()) {
            promptText = String.format(
                GameAssistantConfig.RAG_GUIDE_PROMPT_TEMPLATE,
                safeGameName,
                safeQuestion,
                historyContext,
                context
            );
        } else {
            promptText = String.format(
                GameAssistantConfig.GUIDE_PROMPT_TEMPLATE,
                safeGameName,
                safeQuestion,
                historyContext
            );
        }
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt);
    }

    public String generateGameDialogue(String scenario, String style, String input) {
        GameAssistantConfig.ScenarioType scenarioType = GameAssistantConfig.ScenarioType.fromValue(scenario);
        GameAssistantConfig.DialogueStyle dialogueStyle = GameAssistantConfig.DialogueStyle.fromValue(style);

        String promptText = String.format(
            GameAssistantConfig.DIALOGUE_PROMPT_TEMPLATE,
            scenarioType.name() + "(" + scenarioType.getDescription() + ")",
            dialogueStyle.name() + "(" + dialogueStyle.getDescription() + ")",
            input != null && !input.isBlank() ? input : "你好"
        );
        return chatModel.call(promptText);
    }

    public Flux<ChatResponse> generateGameDialogueStream(String scenario, String style, String input) {
        GameAssistantConfig.ScenarioType scenarioType = GameAssistantConfig.ScenarioType.fromValue(scenario);
        GameAssistantConfig.DialogueStyle dialogueStyle = GameAssistantConfig.DialogueStyle.fromValue(style);

        String promptText = String.format(
            GameAssistantConfig.DIALOGUE_PROMPT_TEMPLATE,
            scenarioType.name() + "(" + scenarioType.getDescription() + ")",
            dialogueStyle.name() + "(" + dialogueStyle.getDescription() + ")",
            input != null && !input.isBlank() ? input : "你好"
        );
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt);
    }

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
