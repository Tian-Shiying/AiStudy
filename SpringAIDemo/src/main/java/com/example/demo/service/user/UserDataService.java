package com.example.demo.service.user;

import com.example.demo.model.user.ChatHistoryItem;
import com.example.demo.model.user.FavoriteItem;
import com.example.demo.model.user.FeedbackItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * 用户数据服务
 * 管理收藏夹和问答历史，基于 .data/user/ 目录 JSON 持久化
 * 通过 deviceId 区分不同浏览器/设备，无需登录
 */
@Slf4j
@Service
public class UserDataService {

    private static final String DATA_DIR = ".data";
    private static final String USER_DIR = "user";
    private static final String FAVORITES_FILE = "favorites.json";
    private static final String HISTORY_FILE = "history.json";
    private static final String FEEDBACK_FILE = "feedback.json";
    private static final int MAX_HISTORY_PER_DEVICE = 100;
    private static final int MAX_FAVORITES_PER_DEVICE = 200;
    private static final int MAX_IMPORT_COUNT = 100;
    private static final int MAX_CONTENT_LENGTH = 10000;
    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_TAG_LENGTH = 50;
    private static final int MAX_FEEDBACK_PER_DEVICE = 100;

    private List<FeedbackItem> feedbacks = new ArrayList<>();

    private final Path dataDir;
    private final ObjectMapper mapper;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private List<FavoriteItem> favorites = new ArrayList<>();
    private List<ChatHistoryItem> histories = new ArrayList<>();

    public UserDataService() {
        this.dataDir = Paths.get(System.getProperty("user.dir"), DATA_DIR, USER_DIR);
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(dataDir);
            loadAll();
            log.info("[UserData] 用户数据加载完成，收藏 {} 条，历史 {} 条，反馈 {} 条",
                    favorites.size(), histories.size(), feedbacks.size());
        } catch (Exception e) {
            log.error("[UserData] 初始化失败: {}", e.getMessage(), e);
        }
    }

    // ==================== 收藏夹 ====================

    public FavoriteItem addFavorite(FavoriteItem item) {
        if (item == null || item.getDeviceId() == null || item.getDeviceId().isBlank()) {
            return null;
        }
        lock.writeLock().lock();
        try {
            item.setId(UUID.randomUUID().toString());
            item.setCreateTime(System.currentTimeMillis());
            favorites.add(item);
            // 限制单设备收藏数量
            trimFavorites(item.getDeviceId());
            saveFavorites();
            return item;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<FavoriteItem> listFavorites(String deviceId, String sourceGame, String type, String tag) {
        lock.readLock().lock();
        try {
            return favorites.stream()
                    .filter(f -> deviceId == null || deviceId.isBlank() || f.getDeviceId().equals(deviceId))
                    .filter(f -> sourceGame == null || sourceGame.isBlank() ||
                            (f.getSourceGame() != null && f.getSourceGame().equalsIgnoreCase(sourceGame)))
                    .filter(f -> type == null || type.isBlank() ||
                            (f.getType() != null && f.getType().equalsIgnoreCase(type)))
                    .filter(f -> tag == null || tag.isBlank() ||
                            (f.getTags() != null && f.getTags().stream().anyMatch(t -> t.equalsIgnoreCase(tag))))
                    .sorted((a, b) -> Long.compare(b.getCreateTime(), a.getCreateTime()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 兼容旧接口：按设备+游戏查询收藏
     */
    public List<FavoriteItem> listFavorites(String deviceId, String sourceGame) {
        return listFavorites(deviceId, sourceGame, null, null);
    }

    public boolean deleteFavorite(String id, String deviceId) {
        lock.writeLock().lock();
        try {
            boolean removed = favorites.removeIf(f -> f.getId().equals(id) &&
                    (deviceId == null || deviceId.isBlank() || f.getDeviceId().equals(deviceId)));
            if (removed) saveFavorites();
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ==================== 问答历史 ====================

    public ChatHistoryItem addHistory(ChatHistoryItem item) {
        if (item == null || item.getDeviceId() == null || item.getDeviceId().isBlank()) {
            return null;
        }
        lock.writeLock().lock();
        try {
            item.setId(UUID.randomUUID().toString());
            item.setTimestamp(System.currentTimeMillis());
            histories.add(item);
            // 限制单设备历史数量，保留最新的
            trimHistories(item.getDeviceId());
            saveHistories();
            return item;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<ChatHistoryItem> listHistories(String deviceId, String game) {
        lock.readLock().lock();
        try {
            return histories.stream()
                    .filter(h -> deviceId == null || deviceId.isBlank() || h.getDeviceId().equals(deviceId))
                    .filter(h -> game == null || game.isBlank() ||
                            (h.getGame() != null && h.getGame().equalsIgnoreCase(game)))
                    .sorted((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取某设备所有标签（去重）
     */
    public List<String> listFavoriteTags(String deviceId) {
        lock.readLock().lock();
        try {
            return favorites.stream()
                    .filter(f -> deviceId == null || deviceId.isBlank() || f.getDeviceId().equals(deviceId))
                    .flatMap(f -> f.getTags() == null ? java.util.stream.Stream.empty() : f.getTags().stream())
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    public boolean deleteHistory(String id, String deviceId) {
        lock.writeLock().lock();
        try {
            boolean removed = histories.removeIf(h -> h.getId().equals(id) &&
                    (deviceId == null || deviceId.isBlank() || h.getDeviceId().equals(deviceId)));
            if (removed) saveHistories();
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean clearHistories(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) return false;
        lock.writeLock().lock();
        try {
            boolean removed = histories.removeIf(h -> h.getDeviceId().equals(deviceId));
            if (removed) saveHistories();
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ==================== 统计 ====================

    public int countFavorites(String deviceId) {
        lock.readLock().lock();
        try {
            return (int) favorites.stream()
                    .filter(f -> deviceId == null || deviceId.isBlank() || f.getDeviceId().equals(deviceId))
                    .count();
        } finally {
            lock.readLock().unlock();
        }
    }

    public int countHistories(String deviceId) {
        lock.readLock().lock();
        try {
            return (int) histories.stream()
                    .filter(h -> deviceId == null || deviceId.isBlank() || h.getDeviceId().equals(deviceId))
                    .count();
        } finally {
            lock.readLock().unlock();
        }
    }

    // ==================== 标签管理 ====================

    public boolean renameTag(String deviceId, String oldTag, String newTag) {
        if (deviceId == null || deviceId.isBlank() || oldTag == null || oldTag.isBlank() || newTag == null) return false;
        lock.writeLock().lock();
        try {
            boolean changed = false;
            for (FavoriteItem f : favorites) {
                if (!f.getDeviceId().equals(deviceId) || f.getTags() == null) continue;
                for (int i = 0; i < f.getTags().size(); i++) {
                    if (f.getTags().get(i).equalsIgnoreCase(oldTag)) {
                        f.getTags().set(i, newTag);
                        changed = true;
                    }
                }
            }
            if (changed) saveFavorites();
            return changed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean mergeTags(String deviceId, String sourceTag, String targetTag) {
        if (deviceId == null || deviceId.isBlank() || sourceTag == null || sourceTag.isBlank()
                || targetTag == null || targetTag.isBlank()) return false;
        lock.writeLock().lock();
        try {
            boolean changed = false;
            for (FavoriteItem f : favorites) {
                if (!f.getDeviceId().equals(deviceId) || f.getTags() == null) continue;
                if (f.getTags().stream().anyMatch(t -> t.equalsIgnoreCase(sourceTag))) {
                    List<String> newTags = new ArrayList<>();
                    boolean hasTarget = false;
                    for (String tag : f.getTags()) {
                        if (tag.equalsIgnoreCase(sourceTag)) {
                            if (!hasTarget) {
                                newTags.add(targetTag);
                                hasTarget = true;
                            }
                        } else if (tag.equalsIgnoreCase(targetTag)) {
                            if (!hasTarget) {
                                newTags.add(targetTag);
                                hasTarget = true;
                            }
                        } else {
                            newTags.add(tag);
                        }
                    }
                    f.setTags(newTags);
                    changed = true;
                }
            }
            if (changed) saveFavorites();
            return changed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean deleteTag(String deviceId, String tag) {
        if (deviceId == null || deviceId.isBlank() || tag == null || tag.isBlank()) return false;
        lock.writeLock().lock();
        try {
            boolean changed = false;
            for (FavoriteItem f : favorites) {
                if (!f.getDeviceId().equals(deviceId) || f.getTags() == null) continue;
                if (f.getTags().removeIf(t -> t.equalsIgnoreCase(tag))) {
                    changed = true;
                }
            }
            if (changed) saveFavorites();
            return changed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ==================== 导入导出 ====================

    public int importFavorites(String deviceId, String json) {
        if (deviceId == null || deviceId.isBlank() || json == null || json.isBlank()) return 0;
        lock.writeLock().lock();
        try {
            List<FavoriteItem> imported = mapper.readValue(json, new TypeReference<>() {});
            if (imported.size() > MAX_IMPORT_COUNT) {
                log.warn("[UserData] 导入收藏数量超过上限 {}，仅处理前 {} 条", MAX_IMPORT_COUNT, MAX_IMPORT_COUNT);
                imported = imported.subList(0, MAX_IMPORT_COUNT);
            }
            int count = 0;
            for (FavoriteItem item : imported) {
                if (item == null || item.getTitle() == null) continue;
                // 字段长度校验
                if (item.getTitle().length() > MAX_TITLE_LENGTH) {
                    item.setTitle(item.getTitle().substring(0, MAX_TITLE_LENGTH));
                }
                if (item.getContent() != null && item.getContent().length() > MAX_CONTENT_LENGTH) {
                    item.setContent(item.getContent().substring(0, MAX_CONTENT_LENGTH));
                }
                if (item.getTags() != null) {
                    item.setTags(item.getTags().stream()
                            .filter(t -> t != null)
                            .map(t -> t.length() > MAX_TAG_LENGTH ? t.substring(0, MAX_TAG_LENGTH) : t)
                            .distinct()
                            .toList());
                }
                // 重置为当前用户
                item.setId(UUID.randomUUID().toString());
                item.setDeviceId(deviceId);
                item.setCreateTime(System.currentTimeMillis());
                favorites.add(item);
                count++;
            }
            trimFavorites(deviceId);
            saveFavorites();
            return count;
        } catch (Exception e) {
            log.error("[UserData] 导入收藏失败: {}", e.getMessage());
            return 0;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ==================== 历史搜索 ====================

    public List<ChatHistoryItem> searchHistories(String deviceId, String keyword) {
        if (deviceId == null || deviceId.isBlank()) return Collections.emptyList();
        lock.readLock().lock();
        try {
            String kw = keyword == null ? "" : keyword.toLowerCase();
            return histories.stream()
                    .filter(h -> h.getDeviceId().equals(deviceId))
                    .filter(h -> kw.isBlank()
                            || (h.getQuestion() != null && h.getQuestion().toLowerCase().contains(kw))
                            || (h.getAnswer() != null && h.getAnswer().toLowerCase().contains(kw)))
                    .sorted((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    // ==================== 用户反馈 ====================

    public boolean addFeedback(String deviceId, String type, String content, String relatedId) {
        if (deviceId == null || deviceId.isBlank() || type == null || type.isBlank()) return false;
        lock.writeLock().lock();
        try {
            FeedbackItem feedback = FeedbackItem.builder()
                    .id(UUID.randomUUID().toString())
                    .deviceId(deviceId)
                    .type(type)
                    .content(content != null && content.length() > MAX_CONTENT_LENGTH ? content.substring(0, MAX_CONTENT_LENGTH) : content)
                    .relatedId(relatedId)
                    .timestamp(System.currentTimeMillis())
                    .build();
            feedbacks.add(feedback);
            trimFeedback(deviceId);
            saveFeedback();
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<FeedbackItem> listFeedback(String deviceId) {
        lock.readLock().lock();
        try {
            return feedbacks.stream()
                    .filter(f -> deviceId == null || deviceId.isBlank() || deviceId.equals(f.getDeviceId()))
                    .sorted((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    // ==================== 持久化 ====================

    private void loadAll() {
        loadFavorites();
        loadHistories();
        loadFeedback();
    }

    private void loadFavorites() {
        Path file = dataDir.resolve(FAVORITES_FILE);
        if (!Files.exists(file)) return;
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            if (json.isBlank()) return;
            favorites = mapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("[UserData] 加载收藏失败: {}", e.getMessage());
            favorites = new ArrayList<>();
        }
    }

    private void loadHistories() {
        Path file = dataDir.resolve(HISTORY_FILE);
        if (!Files.exists(file)) return;
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            if (json.isBlank()) return;
            histories = mapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("[UserData] 加载历史失败: {}", e.getMessage());
            histories = new ArrayList<>();
        }
    }

    private void loadFeedback() {
        Path file = dataDir.resolve(FEEDBACK_FILE);
        if (!Files.exists(file)) return;
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            if (json.isBlank()) return;
            feedbacks = mapper.readValue(json, new TypeReference<List<FeedbackItem>>() {});
        } catch (Exception e) {
            log.warn("[UserData] 加载反馈失败: {}", e.getMessage());
            feedbacks = new ArrayList<>();
        }
    }

    private void saveFavorites() {
        try {
            Path file = dataDir.resolve(FAVORITES_FILE);
            String json = mapper.writeValueAsString(favorites);
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("[UserData] 保存收藏失败: {}", e.getMessage());
        }
    }

    private void saveHistories() {
        try {
            Path file = dataDir.resolve(HISTORY_FILE);
            String json = mapper.writeValueAsString(histories);
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("[UserData] 保存历史失败: {}", e.getMessage());
        }
    }

    private void saveFeedback() {
        try {
            Path file = dataDir.resolve(FEEDBACK_FILE);
            String json = mapper.writeValueAsString(feedbacks);
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("[UserData] 保存反馈失败: {}", e.getMessage());
        }
    }

    private void trimFavorites(String deviceId) {
        List<FavoriteItem> deviceFavorites = favorites.stream()
                .filter(f -> f.getDeviceId().equals(deviceId))
                .sorted((a, b) -> Long.compare(b.getCreateTime(), a.getCreateTime()))
                .collect(Collectors.toList());
        if (deviceFavorites.size() > MAX_FAVORITES_PER_DEVICE) {
            List<String> keepIds = deviceFavorites.stream()
                    .limit(MAX_FAVORITES_PER_DEVICE)
                    .map(FavoriteItem::getId)
                    .collect(Collectors.toList());
            favorites.removeIf(f -> f.getDeviceId().equals(deviceId) && !keepIds.contains(f.getId()));
        }
    }

    private void trimHistories(String deviceId) {
        List<ChatHistoryItem> deviceHistories = histories.stream()
                .filter(h -> h.getDeviceId().equals(deviceId))
                .sorted((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()))
                .collect(Collectors.toList());
        if (deviceHistories.size() > MAX_HISTORY_PER_DEVICE) {
            List<String> keepIds = deviceHistories.stream()
                    .limit(MAX_HISTORY_PER_DEVICE)
                    .map(ChatHistoryItem::getId)
                    .collect(Collectors.toList());
            histories.removeIf(h -> h.getDeviceId().equals(deviceId) && !keepIds.contains(h.getId()));
        }
    }

    private void trimFeedback(String deviceId) {
        List<FeedbackItem> deviceFeedback = feedbacks.stream()
                .filter(f -> f.getDeviceId().equals(deviceId))
                .sorted((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()))
                .collect(Collectors.toList());
        if (deviceFeedback.size() > MAX_FEEDBACK_PER_DEVICE) {
            List<String> keepIds = deviceFeedback.stream()
                    .limit(MAX_FEEDBACK_PER_DEVICE)
                    .map(FeedbackItem::getId)
                    .collect(Collectors.toList());
            feedbacks.removeIf(f -> f.getDeviceId().equals(deviceId) && !keepIds.contains(f.getId()));
        }
    }
}
