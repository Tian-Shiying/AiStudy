package com.example.demo.controller;

import com.example.demo.service.yanyun.YanyunAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

/**
 * 燕云十六声数据管理后台 API
 */
@RestController
@RequestMapping("/yanyun/admin")
@RequiredArgsConstructor
public class YanyunAdminController {

    private final YanyunAdminService adminService;

    /** 获取分类列表及统计 */
    @GetMapping("/categories")
    public Map<String, Object> categories() {
        return success(Map.of("categories", adminService.listCategories()));
    }

    /** 获取某分类数据列表 */
    @GetMapping("/{category}")
    public Map<String, Object> list(@PathVariable String category) {
        List<?> items = adminService.listItems(category);
        return success(Map.of("list", items, "total", items.size()));
    }

    /** 获取单条数据详情 */
    @GetMapping("/{category}/{name}")
    public Map<String, Object> detail(@PathVariable String category, @PathVariable String name) {
        return adminService.getItem(category, name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到数据：" + name));
    }

    /** 创建或更新数据 */
    @PostMapping("/{category}")
    public Map<String, Object> save(@PathVariable String category, @RequestBody Map<String, Object> data) {
        boolean ok = adminService.saveItem(category, data);
        if (ok) {
            return success(Map.of("message", "保存成功（内存中，请执行持久化操作写入文件）"));
        }
        return error("保存失败，请检查数据格式和名称字段");
    }

    /** 删除数据 */
    @DeleteMapping("/{category}/{name}")
    public Map<String, Object> delete(@PathVariable String category, @PathVariable String name) {
        boolean ok = adminService.deleteItem(category, name);
        if (ok) {
            return success(Map.of("message", "删除成功（内存中，请执行持久化操作写入文件）"));
        }
        return error("删除失败");
    }

    /** 保存所有数据到文件 + 重建索引 */
    @PostMapping("/save")
    public Map<String, Object> persist() {
        adminService.persistAndRebuild();
        return success(Map.of("message", "数据已保存到 .data/yanyun/ 并重建索引"));
    }

    /** 仅重建索引 */
    @PostMapping("/rebuild")
    public Map<String, Object> rebuild() {
        adminService.rebuildIndex();
        return success(Map.of("message", "索引重建完成"));
    }

    /** 批量导入 JSON */
    @PostMapping("/import/{category}")
    public Map<String, Object> importJson(@PathVariable String category, @RequestBody Map<String, String> body) {
        String json = body.getOrDefault("data", "[]");
        boolean ok = adminService.importItems(category, json);
        if (ok) {
            return success(Map.of("message", "导入成功（内存中，请执行持久化操作写入文件）"));
        }
        return error("导入失败，请检查 JSON 格式");
    }

    /** 导出 JSON */
    @GetMapping("/export/{category}")
    public Map<String, Object> exportJson(@PathVariable String category) {
        String json = adminService.exportItems(category);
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
