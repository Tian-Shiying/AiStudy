package com.example.demo.service.wuthering;

import com.example.demo.config.GameAssistantConfig;
import com.example.demo.model.common.AssistantChatMessage;
import com.example.demo.service.common.AssistantPromptBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.List;

/**
 * 鸣潮攻略助手服务
 * 基于 DeepSeek AI 模型、角色数据库概要与多轮对话历史提供问答
 */
@Service
@RequiredArgsConstructor
public class WutheringAssistantService {

    private final DeepSeekChatModel chatModel;
    private final ResonatorDatabaseService resonatorDb;
    private final EchoDatabaseService echoDb;

    public String askGuide(String question) {
        return askGuide(question, Collections.emptyList());
    }

    public String askGuide(String question, List<AssistantChatMessage> history) {
        String promptText = buildPrompt(question, history);
        return chatModel.call(promptText);
    }

    public Flux<ChatResponse> askGuideStream(String question) {
        return askGuideStream(question, Collections.emptyList());
    }

    public Flux<ChatResponse> askGuideStream(String question, List<AssistantChatMessage> history) {
        String promptText = buildPrompt(question, history);
        Prompt prompt = new Prompt(new UserMessage(promptText));
        return chatModel.stream(prompt)
                .onErrorResume(e -> Flux.empty());
    }

    private String buildPrompt(String question, List<AssistantChatMessage> history) {
        String dbContext = buildDatabaseContext();
        String historyContext = AssistantPromptBuilder.buildHistoryContext(history);
        String safeQuestion = (question != null && !question.isBlank()) ? question : "请介绍鸣潮的玩法";
        return String.format(
                GameAssistantConfig.WUTHERING_GUIDE_TEMPLATE,
                dbContext,
                historyContext,
                safeQuestion
        );
    }

    private String buildDatabaseContext() {
        StringBuilder sb = new StringBuilder();
        sb.append("当前版本角色数据库概要：\n");
        sb.append("- 5星角色：").append(resonatorDb.query(createQuery(5, true)).size()).append("名限定 + ")
          .append(resonatorDb.query(createQuery(5, false)).size()).append("名常驻\n");
        sb.append("- 4星角色：").append(resonatorDb.query(createQuery(4, null)).size()).append("名\n");
        sb.append("- 声骸套装：").append(echoDb.countByType(com.example.demo.model.wuthering.EchoType.ECHO_SET)).append("套\n");
        sb.append("- 武器：").append(echoDb.countByType(com.example.demo.model.wuthering.EchoType.WEAPON)).append("把\n");
        sb.append("\n版本强势角色推荐：\n");
        for (var r : resonatorDb.findByRole(com.example.demo.model.wuthering.Role.MAIN_DPS).stream().limit(6).toList()) {
            sb.append("- ").append(r.getName())
              .append("（").append(r.getElement().getDisplayName())
              .append("/").append(r.getWeaponType().getDisplayName())
              .append("，").append(r.getRoleDesc()).append("）\n");
        }
        return sb.toString();
    }

    private com.example.demo.model.wuthering.ResonatorQuery createQuery(int rarity, Boolean limited) {
        var q = new com.example.demo.model.wuthering.ResonatorQuery();
        q.setRarity(rarity);
        q.setLimited(limited);
        return q;
    }
}
