package com.example.demo.service.yanyun;

import com.example.demo.config.YanyunAssistantConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 燕云十六声 RAG 检索服务
 * 负责用户提问的上下文检索和组装
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YanyunRagService {

    private final YanyunKnowledgeBaseService knowledgeBaseService;

    /**
     * 检索与问题相关的上下文文本
     *
     * @param query 用户问题
     * @return 拼接后的上下文文本，若无匹配则返回空字符串
     */
    public String retrieveContext(String query) {
        List<YanyunKnowledgeBaseService.SearchResult> results =
                knowledgeBaseService.search(query, YanyunAssistantConfig.MAX_RETRIEVAL_DOCS);

        if (results.isEmpty()) {
            log.debug("[YanyunRAG] 未检索到相关资料: {}", query);
            return "";
        }

        StringBuilder context = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            var result = results.get(i);
            context.append("--- 资料 ").append(i + 1).append(" [相关度:")
                    .append(String.format("%.3f", result.getScore())).append("] ---\n");
            context.append(result.getDocument().getContent()).append("\n\n");
        }

        log.debug("[YanyunRAG] 检索到 {} 条相关资料", results.size());
        return context.toString();
    }

    /**
     * 检索并返回结构化结果（用于 API 返回溯源）
     */
    public List<YanyunKnowledgeBaseService.SearchResult> search(String query, int topK) {
        return knowledgeBaseService.search(query, topK);
    }
}
