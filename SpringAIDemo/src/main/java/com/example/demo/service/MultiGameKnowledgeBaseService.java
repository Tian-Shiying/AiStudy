package com.example.demo.service;

import com.example.demo.model.GameKnowledgeDocument;
import com.example.demo.model.common.KnowledgeDocument;
import com.example.demo.service.common.TfidfIndexEngine;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

/**
 * 多游戏知识库服务
 * 支持从 games/ 目录加载任意游戏的文档数据，基于通用 TF-IDF 引擎构建索引
 */
@Slf4j
@Service
public class MultiGameKnowledgeBaseService {

    private static final int TOP_K_DEFAULT = 5;

    private final Map<String, GameKnowledgeDocument> documentStore = new HashMap<>();
    private final Set<String> loadedGames = new HashSet<>();
    private final TfidfIndexEngine indexEngine = new TfidfIndexEngine(3.0, 0.05);
    private final ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        loadAllGames();
        buildIndex();
        log.info("[MultiGameKB] 多游戏知识库初始化完成: {} 个游戏, {} 个文档",
                loadedGames.size(), indexEngine.getTotalDocs());
    }

    // ========== 数据加载 ==========

    private void loadAllGames() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:games/*/documents.json");
            for (Resource resource : resources) {
                loadGameDocuments(resource);
            }
        } catch (Exception e) {
            log.warn("[MultiGameKB] 扫描游戏数据失败: {}", e.getMessage());
        }
    }

    private void loadGameDocuments(Resource resource) {
        try (InputStream is = resource.getInputStream()) {
            List<Map<String, Object>> rawList = mapper.readValue(is, new TypeReference<>() {});
            String gameName = null;
            int count = 0;
            for (Map<String, Object> raw : rawList) {
                GameKnowledgeDocument doc = fromMap(raw);
                if (doc.getId() == null) {
                    doc.setId((doc.getGame() != null ? doc.getGame() : "unknown") + "-" + (doc.getTitle() != null ? doc.getTitle() : UUID.randomUUID().toString()));
                }
                documentStore.put(doc.getId(), doc);
                if (doc.getGame() != null) {
                    gameName = doc.getGame();
                    loadedGames.add(doc.getGame());
                }
                count++;
            }
            log.info("[MultiGameKB] 加载游戏 [{}]: {} 条文档", gameName, count);
        } catch (Exception e) {
            log.warn("[MultiGameKB] 加载文档失败 {}: {}", resource.getFilename(), e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private GameKnowledgeDocument fromMap(Map<String, Object> map) {
        return GameKnowledgeDocument.builder()
                .id((String) map.get("id"))
                .game((String) map.get("game"))
                .category((String) map.get("category"))
                .title((String) map.get("title"))
                .content((String) map.get("content"))
                .metadata((Map<String, String>) map.get("metadata"))
                .weight(map.get("weight") != null ? ((Number) map.get("weight")).doubleValue() : 1.0)
                .build();
    }

    // ========== 索引构建 ==========

    public synchronized void buildIndex() {
        List<KnowledgeDocument> docs = documentStore.values().stream()
                .map(this::toKnowledgeDocument)
                .toList();
        indexEngine.buildIndex(docs);
    }

    private KnowledgeDocument toKnowledgeDocument(GameKnowledgeDocument doc) {
        return KnowledgeDocument.builder()
                .id(doc.getId())
                .game(doc.getGame())
                .category(doc.getCategory())
                .title(doc.getTitle())
                .content(doc.getContent())
                .metadata(doc.getMetadata())
                .weight(doc.getWeight())
                .build();
    }

    // ========== 检索 ==========

    public List<TfidfIndexEngine.SearchResult> search(String query, String gameFilter, int topK) {
        return indexEngine.search(query, gameFilter, topK);
    }

    public List<TfidfIndexEngine.SearchResult> search(String query, String gameFilter) {
        return search(query, gameFilter, TOP_K_DEFAULT);
    }

    public String retrieveContext(String query, String gameFilter) {
        return indexEngine.retrieveContext(query, gameFilter, TOP_K_DEFAULT);
    }

    // ========== 状态查询 ==========

    public Set<String> getLoadedGames() {
        return Collections.unmodifiableSet(loadedGames);
    }

    public int getTotalDocs() {
        return indexEngine.getTotalDocs();
    }

    public boolean hasGameData(String game) {
        if (game == null || game.isBlank()) return !loadedGames.isEmpty();
        return loadedGames.contains(game);
    }

}
