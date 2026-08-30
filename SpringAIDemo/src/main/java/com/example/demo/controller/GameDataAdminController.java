package com.example.demo.controller;

import com.example.demo.service.common.GameDataAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用游戏数据管理后台 API
 * 支持任意已注册 GameDataProvider 的游戏数据进行 CRUD、导入导出、索引重建
 */
@RestController
@RequestMapping("/{game}/admin")
@RequiredArgsConstructor
public class GameDataAdminController {

    private final GameDataAdminService adminService;

    /** 获取已注册游戏列表 */
    @GetMapping("/games")
    public Map<String, Object> listGames() {
        return success(Map.of("games", adminService.listGames()));
    }

    /** 获取某游戏的分类列表 */
    @GetMapping("/categories")
    public Map<String, Object> categories(@PathVariable String game) {
        return success(Map.of("categories", adminService.listCategories(game)));
    }

    /** 获取某分类数据列表 */
    @GetMapping("/items/{category}")
    public Map<String, Object> list(
            @PathVariable String game,
            @PathVariable String category) {
        List<?> items = adminService.listItems(game, category);
        return success(Map.of("list", items, "total", items.size()));
    }

    /** 获取单条数据详情 */
    @GetMapping("/items/{category}/{name}")
    public Map<String, Object> detail(
            @PathVariable String game,
            @PathVariable String category,
            @PathVariable String name) {
        return adminService.getItem(game, category, name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到数据：" + name));
    }

    /** 保存数据 */
    @PostMapping("/items/{category}")
    public Map<String, Object> save(
            @PathVariable String game,
            @PathVariable String category,
            @RequestBody Map<String, Object> data) {
        boolean ok = adminService.saveItem(game, category, data);
        if (ok) {
            return success(Map.of("message", "保存成功（内存中，请执行持久化操作写入文件）"));
        }
        return error("保存失败，请检查数据格式和名称字段");
    }

    /** 删除数据 */
    @DeleteMapping("/items/{category}/{name}")
    public Map<String, Object> delete(
            @PathVariable String game,
            @PathVariable String category,
            @PathVariable String name) {
        boolean ok = adminService.deleteItem(game, category, name);
        if (ok) {
            return success(Map.of("message", "删除成功（内存中，请执行持久化操作写入文件）"));
        }
        return error("删除失败");
    }

    /** 保存所有数据到文件 + 重建索引 */
    @PostMapping("/save")
    public Map<String, Object> persist(@PathVariable String game) {
        adminService.persistAndRebuild(game);
        return success(Map.of("message", "数据已保存并重建索引"));
    }

    /** 仅重建索引 */
    @PostMapping("/rebuild")
    public Map<String, Object> rebuild(@PathVariable String game) {
        adminService.rebuildIndex(game);
        return success(Map.of("message", "索引重建完成"));
    }

    /** 批量导入 JSON */
    @PostMapping("/items/{category}/import")
    public Map<String, Object> importJson(
            @PathVariable String game,
            @PathVariable String category,
            @RequestBody Map<String, String> body) {
        String json = body.getOrDefault("data", "[]");
        boolean ok = adminService.importItems(game, category, json);
        if (ok) {
            return success(Map.of("message", "导入成功（内存中，请执行持久化操作写入文件）"));
        }
        return error("导入失败，请检查 JSON 格式");
    }

    /** 导出 JSON */
    @GetMapping("/items/{category}/export")
    public Map<String, Object> exportJson(
            @PathVariable String game,
            @PathVariable String category) {
        String json = adminService.exportItems(game, category);
        return success(Map.of("data", json, "category", category));
    }

    // ========== 响应辅助方法 ==========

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
