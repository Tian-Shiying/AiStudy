package com.example.demo.service.common;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 游戏数据提供者通用接口
 * 各游戏的数据管理服务实现此接口后，可被通用管理后台统一管理
 */
public interface GameDataProvider {

    /**
     * 获取游戏唯一标识
     */
    String getGameKey();

    /**
     * 获取游戏显示名称
     */
    default String getGameName() {
        return getGameKey();
    }

    /**
     * 获取所有分类信息
     *
     * @return 分类列表，每个分类包含 key、name、count、icon、fields 等
     */
    List<Map<String, Object>> listCategories();

    /**
     * 获取某分类下的所有数据
     */
    List<?> listItems(String category);

    /**
     * 获取单条数据详情
     */
    Optional<?> getItem(String category, String name);

    /**
     * 保存数据（新增或更新）
     */
    boolean saveItem(String category, Map<String, Object> data);

    /**
     * 删除数据
     */
    boolean deleteItem(String category, String name);

    /**
     * 批量导入 JSON 数据
     */
    boolean importItems(String category, String json);

    /**
     * 导出某分类数据为 JSON
     */
    String exportItems(String category);

    /**
     * 持久化所有数据到文件
     */
    void persistAllData();

    /**
     * 重建索引
     */
    void rebuildIndex();

    /**
     * 持久化并重建索引
     */
    default void persistAndRebuild() {
        persistAllData();
        rebuildIndex();
    }
}
