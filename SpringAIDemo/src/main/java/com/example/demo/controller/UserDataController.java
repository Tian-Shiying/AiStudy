package com.example.demo.controller;

import com.example.demo.model.user.ChatHistoryItem;
import com.example.demo.model.user.FavoriteItem;
import com.example.demo.service.user.UserDataService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户数据控制器
 * 提供收藏夹和问答历史的 CRUD 接口
 * 通过 deviceId 区分匿名用户
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserDataController {

    private final UserDataService userDataService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== 收藏夹 ====================

    /**
     * 添加收藏
     * POST /user/favorites
     * Body: { deviceId, type, title, content, sourceGame, relatedName }
     */
    @PostMapping("/favorites")
    public Map<String, Object> addFavorite(@RequestBody FavoriteItem item) {
        FavoriteItem saved = userDataService.addFavorite(item);
        if (saved == null) {
            return error("参数错误：deviceId 不能为空");
        }
        return success(saved);
    }

    /**
     * 查询收藏列表
     * GET /user/favorites?deviceId=xxx&sourceGame=wuthering&type=build&tag=PVE
     */
    @GetMapping("/favorites")
    public Map<String, Object> listFavorites(
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String sourceGame,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String tag) {
        List<FavoriteItem> list = userDataService.listFavorites(deviceId, sourceGame, type, tag);
        return success(Map.of("favorites", list, "total", list.size()));
    }

    /**
     * 获取某设备所有收藏标签
     * GET /user/favorites/tags?deviceId=xxx
     */
    @GetMapping("/favorites/tags")
    public Map<String, Object> listFavoriteTags(@RequestParam(required = false) String deviceId) {
        List<String> tags = userDataService.listFavoriteTags(deviceId);
        return success(Map.of("tags", tags));
    }

    /**
     * 删除收藏
     * DELETE /user/favorites/{id}?deviceId=xxx
     */
    @DeleteMapping("/favorites/{id}")
    public Map<String, Object> deleteFavorite(
            @PathVariable String id,
            @RequestParam(required = false) String deviceId) {
        boolean deleted = userDataService.deleteFavorite(id, deviceId);
        if (!deleted) {
            return error("收藏不存在或无权限");
        }
        return success(Map.of("deleted", true));
    }

    // ==================== 问答历史 ====================

    /**
     * 添加问答历史
     * POST /user/history
     * Body: { deviceId, game, question, answer }
     */
    @PostMapping("/history")
    public Map<String, Object> addHistory(@RequestBody ChatHistoryItem item) {
        ChatHistoryItem saved = userDataService.addHistory(item);
        if (saved == null) {
            return error("参数错误：deviceId 不能为空");
        }
        return success(saved);
    }

    /**
     * 查询问答历史
     * GET /user/history?deviceId=xxx&game=wuthering
     */
    @GetMapping("/history")
    public Map<String, Object> listHistories(
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String game) {
        List<ChatHistoryItem> list = userDataService.listHistories(deviceId, game);
        return success(Map.of("histories", list, "total", list.size()));
    }

    /**
     * 删除单条历史
     * DELETE /user/history/{id}?deviceId=xxx
     */
    @DeleteMapping("/history/{id}")
    public Map<String, Object> deleteHistory(
            @PathVariable String id,
            @RequestParam(required = false) String deviceId) {
        boolean deleted = userDataService.deleteHistory(id, deviceId);
        if (!deleted) {
            return error("历史记录不存在或无权限");
        }
        return success(Map.of("deleted", true));
    }

    /**
     * 清空某设备全部历史
     * DELETE /user/history?deviceId=xxx
     */
    @DeleteMapping("/history")
    public Map<String, Object> clearHistories(@RequestParam String deviceId) {
        boolean cleared = userDataService.clearHistories(deviceId);
        return success(Map.of("cleared", cleared));
    }

    // ==================== 统计 ====================

    /**
     * 用户数据统计
     * GET /user/stats?deviceId=xxx
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats(@RequestParam(required = false) String deviceId) {
        return success(Map.of(
                "favoriteCount", userDataService.countFavorites(deviceId),
                "historyCount", userDataService.countHistories(deviceId)
        ));
    }

    // ==================== 导出 ====================

    /**
     * 导入收藏（JSON）
     * POST /user/favorites/import?deviceId=xxx
     */
    @PostMapping("/favorites/import")
    public Map<String, Object> importFavorites(
            @RequestParam(required = false) String deviceId,
            @RequestBody Map<String, String> body) {
        if (deviceId == null || deviceId.isBlank()) {
            return error("deviceId 不能为空");
        }
        String json = body.getOrDefault("data", "[]");
        int count = userDataService.importFavorites(deviceId, json);
        if (count > 0) {
            return success(Map.of("imported", count));
        }
        return error("导入失败，请检查 JSON 格式");
    }

    /**
     * 重命名标签
     * POST /user/favorites/tags/rename?deviceId=xxx&oldTag=xxx&newTag=xxx
     */
    @PostMapping("/favorites/tags/rename")
    public Map<String, Object> renameTag(
            @RequestParam(required = false) String deviceId,
            @RequestParam String oldTag,
            @RequestParam String newTag) {
        if (deviceId == null || deviceId.isBlank()) {
            return error("deviceId 不能为空");
        }
        boolean ok = userDataService.renameTag(deviceId, oldTag, newTag);
        return ok ? success(Map.of("renamed", true)) : error("重命名失败");
    }

    /**
     * 合并标签
     * POST /user/favorites/tags/merge?deviceId=xxx&sourceTag=xxx&targetTag=xxx
     */
    @PostMapping("/favorites/tags/merge")
    public Map<String, Object> mergeTags(
            @RequestParam(required = false) String deviceId,
            @RequestParam String sourceTag,
            @RequestParam String targetTag) {
        if (deviceId == null || deviceId.isBlank()) {
            return error("deviceId 不能为空");
        }
        boolean ok = userDataService.mergeTags(deviceId, sourceTag, targetTag);
        return ok ? success(Map.of("merged", true)) : error("合并失败");
    }

    /**
     * 删除标签
     * DELETE /user/favorites/tags?deviceId=xxx&tag=xxx
     */
    @DeleteMapping("/favorites/tags")
    public Map<String, Object> deleteTag(
            @RequestParam(required = false) String deviceId,
            @RequestParam String tag) {
        if (deviceId == null || deviceId.isBlank()) {
            return error("deviceId 不能为空");
        }
        boolean ok = userDataService.deleteTag(deviceId, tag);
        return ok ? success(Map.of("deleted", true)) : error("删除失败或标签不存在");
    }

    /**
     * 搜索问答历史
     * GET /user/history/search?deviceId=xxx&keyword=xxx
     */
    @GetMapping("/history/search")
    public Map<String, Object> searchHistories(
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String keyword) {
        if (deviceId == null || deviceId.isBlank()) {
            return error("deviceId 不能为空");
        }
        List<ChatHistoryItem> list = userDataService.searchHistories(deviceId, keyword);
        return success(Map.of("histories", list, "total", list.size()));
    }

    /**
     * 提交用户反馈
     * POST /user/feedback?deviceId=xxx
     */
    @PostMapping("/feedback")
    public Map<String, Object> addFeedback(
            @RequestParam(required = false) String deviceId,
            @RequestBody Map<String, String> body) {
        if (deviceId == null || deviceId.isBlank()) {
            return error("deviceId 不能为空");
        }
        String type = body.getOrDefault("type", "");
        String content = body.getOrDefault("content", "");
        String relatedId = body.getOrDefault("relatedId", "");
        boolean ok = userDataService.addFeedback(deviceId, type, content, relatedId);
        return ok ? success(Map.of("submitted", true)) : error("提交失败");
    }

    /**
     * 导出用户数据
     * GET /user/export?deviceId=xxx&format=json|markdown
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportUserData(
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false, defaultValue = "json") String format) {
        if (deviceId == null || deviceId.isBlank()) {
            return ResponseEntity.badRequest().body("deviceId 不能为空".getBytes(StandardCharsets.UTF_8));
        }

        List<FavoriteItem> favorites = userDataService.listFavorites(deviceId, null);
        List<ChatHistoryItem> histories = userDataService.listHistories(deviceId, null);

        String content;
        String filename;
        String contentType;

        if ("markdown".equalsIgnoreCase(format)) {
            content = buildMarkdown(deviceId, favorites, histories);
            filename = "game-assistant-export-" + timestamp() + ".md";
            contentType = "text/markdown; charset=UTF-8";
        } else {
            try {
                content = objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsString(Map.of("favorites", favorites, "histories", histories));
            } catch (JsonProcessingException e) {
                return ResponseEntity.internalServerError()
                        .body(("导出失败：" + e.getMessage()).getBytes(StandardCharsets.UTF_8));
            }
            filename = "game-assistant-export-" + timestamp() + ".json";
            contentType = "application/json; charset=UTF-8";
        }

        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDispositionFormData("attachment", encodedFilename);

        return ResponseEntity.ok()
                .headers(headers)
                .body(content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildMarkdown(String deviceId, List<FavoriteItem> favorites, List<ChatHistoryItem> histories) {
        StringBuilder sb = new StringBuilder();
        sb.append("# 游戏攻略助手 - 用户数据导出\n\n");
        sb.append("- 设备ID：").append(deviceId).append("\n");
        sb.append("- 导出时间：").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");

        sb.append("## ⭐ 我的收藏（").append(favorites.size()).append(" 条）\n\n");
        for (FavoriteItem f : favorites) {
            sb.append("### ").append(f.getTitle()).append("\n\n");
            sb.append("- 来源：").append(f.getSourceGame()).append("\n");
            sb.append("- 类型：").append(f.getType()).append("\n");
            if (f.getRelatedName() != null && !f.getRelatedName().isBlank()) {
                sb.append("- 关联：").append(f.getRelatedName()).append("\n");
            }
            sb.append("- 时间：").append(formatTime(f.getCreateTime())).append("\n\n");
            sb.append("```\n").append(f.getContent()).append("\n```\n\n");
        }

        sb.append("## 💬 问答历史（").append(histories.size()).append(" 条）\n\n");
        for (ChatHistoryItem h : histories) {
            sb.append("### Q：").append(h.getQuestion()).append("\n\n");
            sb.append("- 游戏：").append(h.getGame()).append("\n");
            sb.append("- 时间：").append(formatTime(h.getTimestamp())).append("\n\n");
            sb.append("**A：** ").append(h.getAnswer()).append("\n\n");
        }
        return sb.toString();
    }

    private String formatTime(long ts) {
        return LocalDateTime.ofEpochSecond(ts / 1000, 0, java.time.ZoneOffset.ofHours(8))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }

    // ==================== 通用响应 ====================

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
