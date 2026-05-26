package com.example.demo.service.yanyun;

import com.example.demo.model.yanyun.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 燕云十六声数据管理服务
 * 提供增删改查、保存、导入导出
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YanyunAdminService {

    private final YanyunKnowledgeBaseService knowledgeBaseService;
    private final ObjectMapper mapper = new ObjectMapper();

    // ========== 分类信息 ==========

    public List<Map<String, Object>> listCategories() {
        return List.of(
                Map.of("key", "martialArts", "name", "武学", "count", knowledgeBaseService.getMartialArtMap().size(),
                        "icon", "⚔️", "fields", List.of("name", "weaponType", "faction", "difficulty", "suitFor")),
                Map.of("key", "heartMethods", "name", "心法", "count", knowledgeBaseService.getHeartMethodMap().size(),
                        "icon", "📿", "fields", List.of("name", "type", "rarity")),
                Map.of("key", "equipments", "name", "装备", "count", knowledgeBaseService.getEquipmentMap().size(),
                        "icon", "🛡️", "fields", List.of("name", "slot", "rarity", "setName")),
                Map.of("key", "skills", "name", "奇术", "count", knowledgeBaseService.getSkillMap().size(),
                        "icon", "🔮", "fields", List.of("name", "type", "category")),
                Map.of("key", "dungeons", "name", "副本", "count", knowledgeBaseService.getDungeonMap().size(),
                        "icon", "🏰", "fields", List.of("name", "type", "difficulty")),
                Map.of("key", "quests", "name", "任务", "count", knowledgeBaseService.getQuestMap().size(),
                        "icon", "📜", "fields", List.of("name", "type", "location"))
        );
    }

    // ========== 列表查询 ==========

    @SuppressWarnings("unchecked")
    public List<?> listItems(String category) {
        return switch (category) {
            case "martialArts" -> new ArrayList<>(knowledgeBaseService.getMartialArtMap().values());
            case "heartMethods" -> new ArrayList<>(knowledgeBaseService.getHeartMethodMap().values());
            case "equipments" -> new ArrayList<>(knowledgeBaseService.getEquipmentMap().values());
            case "skills" -> new ArrayList<>(knowledgeBaseService.getSkillMap().values());
            case "dungeons" -> new ArrayList<>(knowledgeBaseService.getDungeonMap().values());
            case "quests" -> new ArrayList<>(knowledgeBaseService.getQuestMap().values());
            default -> Collections.emptyList();
        };
    }

    @SuppressWarnings("unchecked")
    public Optional<?> getItem(String category, String name) {
        return switch (category) {
            case "martialArts" -> Optional.ofNullable(knowledgeBaseService.getMartialArtMap().get(name));
            case "heartMethods" -> Optional.ofNullable(knowledgeBaseService.getHeartMethodMap().get(name));
            case "equipments" -> Optional.ofNullable(knowledgeBaseService.getEquipmentMap().get(name));
            case "skills" -> Optional.ofNullable(knowledgeBaseService.getSkillMap().get(name));
            case "dungeons" -> Optional.ofNullable(knowledgeBaseService.getDungeonMap().get(name));
            case "quests" -> Optional.ofNullable(knowledgeBaseService.getQuestMap().get(name));
            default -> Optional.empty();
        };
    }

    // ========== 增删改 ==========

    public boolean saveItem(String category, Map<String, Object> data) {
        try {
            switch (category) {
                case "martialArts" -> {
                    MartialArt obj = mapper.convertValue(data, MartialArt.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    knowledgeBaseService.putMartialArt(obj);
                }
                case "heartMethods" -> {
                    HeartMethod obj = mapper.convertValue(data, HeartMethod.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    knowledgeBaseService.putHeartMethod(obj);
                }
                case "equipments" -> {
                    YanyunEquipment obj = mapper.convertValue(data, YanyunEquipment.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    knowledgeBaseService.putEquipment(obj);
                }
                case "skills" -> {
                    Skill obj = mapper.convertValue(data, Skill.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    knowledgeBaseService.putSkill(obj);
                }
                case "dungeons" -> {
                    Dungeon obj = mapper.convertValue(data, Dungeon.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    knowledgeBaseService.putDungeon(obj);
                }
                case "quests" -> {
                    Quest obj = mapper.convertValue(data, Quest.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    knowledgeBaseService.putQuest(obj);
                }
                default -> { return false; }
            }
            return true;
        } catch (Exception e) {
            log.error("[Admin] 保存失败: {}", e.getMessage());
            return false;
        }
    }

    public boolean deleteItem(String category, String name) {
        switch (category) {
            case "martialArts" -> knowledgeBaseService.removeMartialArt(name);
            case "heartMethods" -> knowledgeBaseService.removeHeartMethod(name);
            case "equipments" -> knowledgeBaseService.removeEquipment(name);
            case "skills" -> knowledgeBaseService.removeSkill(name);
            case "dungeons" -> knowledgeBaseService.removeDungeon(name);
            case "quests" -> knowledgeBaseService.removeQuest(name);
            default -> { return false; }
        }
        return true;
    }

    // ========== 保存与索引 ==========

    public void persistAndRebuild() {
        knowledgeBaseService.saveAllData();
        knowledgeBaseService.rebuildIndex();
        log.info("[Admin] 数据已持久化并重建索引");
    }

    public void rebuildIndex() {
        knowledgeBaseService.rebuildIndex();
    }

    // ========== 导入导出 ==========

    @SuppressWarnings("unchecked")
    public boolean importItems(String category, String json) {
        try {
            switch (category) {
                case "martialArts" -> {
                    List<MartialArt> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(knowledgeBaseService::putMartialArt);
                }
                case "heartMethods" -> {
                    List<HeartMethod> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(knowledgeBaseService::putHeartMethod);
                }
                case "equipments" -> {
                    List<YanyunEquipment> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(knowledgeBaseService::putEquipment);
                }
                case "skills" -> {
                    List<Skill> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(knowledgeBaseService::putSkill);
                }
                case "dungeons" -> {
                    List<Dungeon> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(knowledgeBaseService::putDungeon);
                }
                case "quests" -> {
                    List<Quest> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(knowledgeBaseService::putQuest);
                }
                default -> { return false; }
            }
            return true;
        } catch (Exception e) {
            log.error("[Admin] 导入失败: {}", e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public String exportItems(String category) {
        try {
            List<?> items = listItems(category);
            return mapper.writeValueAsString(items);
        } catch (Exception e) {
            log.error("[Admin] 导出失败: {}", e.getMessage());
            return "[]";
        }
    }
}
