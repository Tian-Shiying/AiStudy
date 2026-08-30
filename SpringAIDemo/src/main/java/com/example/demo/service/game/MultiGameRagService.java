package com.example.demo.service.game;

import com.example.demo.service.MultiGameKnowledgeBaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 多游戏 RAG 服务
 * 封装知识库检索，为 GameAssistantService 提供 RAG 上下文
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MultiGameRagService {

    private final MultiGameKnowledgeBaseService knowledgeBaseService;

    /**
     * 检索指定游戏的知识库上下文
     *
     * @param gameName 游戏名称，null/blank 表示不限游戏
     * @param query    用户查询
     * @return 格式化的检索结果文本，若无结果返回空字符串
     */
    public String retrieveContext(String gameName, String query) {
        if (query == null || query.isBlank()) {
            return "";
        }
        String context = knowledgeBaseService.retrieveContext(query, gameName);
        if (!context.isBlank()) {
            log.info("[MultiGameRAG] 游戏=[{}] 查询=[{}] 检索到上下文", gameName, query);
        }
        return context;
    }

    /**
     * 检查指定游戏是否有本地知识库数据
     */
    public boolean hasGameData(String gameName) {
        return knowledgeBaseService.hasGameData(gameName);
    }

    /**
     * 获取已加载的所有游戏名称
     */
    public Set<String> getLoadedGames() {
        return knowledgeBaseService.getLoadedGames();
    }

    /**
     * 获取文档总数
     */
    public int getTotalDocs() {
        return knowledgeBaseService.getTotalDocs();
    }
}
