package com.example.demo.service.common;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 通用游戏数据管理后台服务
 * 聚合所有 GameDataProvider，按 gameKey 路由管理请求
 */
@Slf4j
@Service
public class GameDataAdminService {

    private final List<GameDataProvider> providers;
    private final Map<String, GameDataProvider> providerMap = new HashMap<>();

    public GameDataAdminService(List<GameDataProvider> providers) {
        this.providers = providers;
    }

    @PostConstruct
    public void init() {
        for (GameDataProvider provider : providers) {
            providerMap.put(provider.getGameKey().toLowerCase(), provider);
            log.info("[GameDataAdmin] 注册数据提供者: {}({})", provider.getGameName(), provider.getGameKey());
        }
    }

    private GameDataProvider getProvider(String gameKey) {
        return providerMap.get(gameKey != null ? gameKey.toLowerCase() : "");
    }

    /**
     * 获取所有已注册的游戏
     */
    public List<Map<String, String>> listGames() {
        return providers.stream()
                .map(p -> Map.of(
                        "key", p.getGameKey(),
                        "name", p.getGameName()
                ))
                .toList();
    }

    /**
     * 获取某游戏的所有分类
     */
    public List<Map<String, Object>> listCategories(String gameKey) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return Collections.emptyList();
        return provider.listCategories();
    }

    /**
     * 获取某分类下的所有数据
     */
    public List<?> listItems(String gameKey, String category) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return Collections.emptyList();
        return provider.listItems(category);
    }

    /**
     * 获取单条数据详情
     */
    public Optional<?> getItem(String gameKey, String category, String name) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return Optional.empty();
        return provider.getItem(category, name);
    }

    /**
     * 保存数据
     */
    public boolean saveItem(String gameKey, String category, Map<String, Object> data) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return false;
        return provider.saveItem(category, data);
    }

    /**
     * 删除数据
     */
    public boolean deleteItem(String gameKey, String category, String name) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return false;
        return provider.deleteItem(category, name);
    }

    /**
     * 批量导入 JSON
     */
    public boolean importItems(String gameKey, String category, String json) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return false;
        return provider.importItems(category, json);
    }

    /**
     * 导出 JSON
     */
    public String exportItems(String gameKey, String category) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return "[]";
        return provider.exportItems(category);
    }

    /**
     * 持久化并重建索引
     */
    public void persistAndRebuild(String gameKey) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return;
        provider.persistAndRebuild();
    }

    /**
     * 仅重建索引
     */
    public void rebuildIndex(String gameKey) {
        GameDataProvider provider = getProvider(gameKey);
        if (provider == null) return;
        provider.rebuildIndex();
    }
}
