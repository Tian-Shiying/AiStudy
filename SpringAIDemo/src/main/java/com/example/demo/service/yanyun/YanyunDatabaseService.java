package com.example.demo.service.yanyun;

import com.example.demo.model.yanyun.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 燕云十六声结构化数据查询服务
 * 提供武学、心法、装备的 CRUD 和筛选查询
 */
@Service
@RequiredArgsConstructor
public class YanyunDatabaseService {

    private final YanyunKnowledgeBaseService knowledgeBaseService;

    // ========== 武学查询 ==========

    public List<MartialArt> listAllMartialArts() {
        return new ArrayList<>(knowledgeBaseService.getMartialArtMap().values());
    }

    public Optional<MartialArt> getMartialArt(String name) {
        return Optional.ofNullable(knowledgeBaseService.getMartialArtMap().get(name));
    }

    public List<MartialArt> searchMartialArts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return listAllMartialArts();
        }
        String lower = keyword.toLowerCase();
        return knowledgeBaseService.getMartialArtMap().values().stream()
                .filter(a -> matches(a.getName(), lower)
                        || matches(a.getWeaponType(), lower)
                        || matches(a.getFaction(), lower)
                        || matches(a.getDescription(), lower))
                .collect(Collectors.toList());
    }

    public List<MartialArt> filterMartialArts(String weaponType, String faction, String difficulty) {
        return knowledgeBaseService.getMartialArtMap().values().stream()
                .filter(a -> weaponType == null || weaponType.isBlank() || matches(a.getWeaponType(), weaponType))
                .filter(a -> faction == null || faction.isBlank() || matches(a.getFaction(), faction))
                .filter(a -> difficulty == null || difficulty.isBlank() || matches(a.getDifficulty(), difficulty))
                .collect(Collectors.toList());
    }

    public List<String> listAllWeaponTypes() {
        return knowledgeBaseService.getMartialArtMap().values().stream()
                .map(MartialArt::getWeaponType)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> listAllFactions() {
        return knowledgeBaseService.getMartialArtMap().values().stream()
                .map(MartialArt::getFaction)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ========== 心法查询 ==========

    public List<HeartMethod> listAllHeartMethods() {
        return new ArrayList<>(knowledgeBaseService.getHeartMethodMap().values());
    }

    public Optional<HeartMethod> getHeartMethod(String name) {
        return Optional.ofNullable(knowledgeBaseService.getHeartMethodMap().get(name));
    }

    public List<HeartMethod> searchHeartMethods(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return listAllHeartMethods();
        }
        String lower = keyword.toLowerCase();
        return knowledgeBaseService.getHeartMethodMap().values().stream()
                .filter(h -> matches(h.getName(), lower)
                        || matches(h.getType(), lower)
                        || matches(h.getDescription(), lower))
                .collect(Collectors.toList());
    }

    public List<HeartMethod> filterHeartMethods(String type, String rarity) {
        return knowledgeBaseService.getHeartMethodMap().values().stream()
                .filter(h -> type == null || type.isBlank() || matches(h.getType(), type))
                .filter(h -> rarity == null || rarity.isBlank() || matches(h.getRarity(), rarity))
                .collect(Collectors.toList());
    }

    public List<String> listAllHeartMethodTypes() {
        return knowledgeBaseService.getHeartMethodMap().values().stream()
                .map(HeartMethod::getType)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ========== 装备查询 ==========

    public List<YanyunEquipment> listAllEquipments() {
        return new ArrayList<>(knowledgeBaseService.getEquipmentMap().values());
    }

    // ========== 奇术查询 ==========

    public List<Skill> listAllSkills() {
        return new ArrayList<>(knowledgeBaseService.getSkillMap().values());
    }

    public Optional<Skill> getSkill(String name) {
        return Optional.ofNullable(knowledgeBaseService.getSkillMap().get(name));
    }

    public List<Skill> searchSkills(String keyword) {
        if (keyword == null || keyword.isBlank()) return listAllSkills();
        String lower = keyword.toLowerCase();
        return knowledgeBaseService.getSkillMap().values().stream()
                .filter(s -> matches(s.getName(), lower) || matches(s.getType(), lower)
                        || matches(s.getCategory(), lower) || matches(s.getDescription(), lower))
                .collect(Collectors.toList());
    }

    public List<Skill> filterSkills(String type, String category) {
        return knowledgeBaseService.getSkillMap().values().stream()
                .filter(s -> type == null || type.isBlank() || matches(s.getType(), type))
                .filter(s -> category == null || category.isBlank() || matches(s.getCategory(), category))
                .collect(Collectors.toList());
    }

    public List<String> listAllSkillTypes() {
        return knowledgeBaseService.getSkillMap().values().stream()
                .map(Skill::getType).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> listAllSkillCategories() {
        return knowledgeBaseService.getSkillMap().values().stream()
                .map(Skill::getCategory).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    // ========== 副本查询 ==========

    public List<Dungeon> listAllDungeons() {
        return new ArrayList<>(knowledgeBaseService.getDungeonMap().values());
    }

    public Optional<Dungeon> getDungeon(String name) {
        return Optional.ofNullable(knowledgeBaseService.getDungeonMap().get(name));
    }

    public List<Dungeon> searchDungeons(String keyword) {
        if (keyword == null || keyword.isBlank()) return listAllDungeons();
        String lower = keyword.toLowerCase();
        return knowledgeBaseService.getDungeonMap().values().stream()
                .filter(d -> matches(d.getName(), lower) || matches(d.getType(), lower)
                        || matches(d.getDifficulty(), lower) || matches(d.getDescription(), lower))
                .collect(Collectors.toList());
    }

    public List<Dungeon> filterDungeons(String type, String difficulty) {
        return knowledgeBaseService.getDungeonMap().values().stream()
                .filter(d -> type == null || type.isBlank() || matches(d.getType(), type))
                .filter(d -> difficulty == null || difficulty.isBlank() || matches(d.getDifficulty(), difficulty))
                .collect(Collectors.toList());
    }

    public List<String> listAllDungeonTypes() {
        return knowledgeBaseService.getDungeonMap().values().stream()
                .map(Dungeon::getType).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    // ========== 任务查询 ==========

    public List<Quest> listAllQuests() {
        return new ArrayList<>(knowledgeBaseService.getQuestMap().values());
    }

    public Optional<Quest> getQuest(String name) {
        return Optional.ofNullable(knowledgeBaseService.getQuestMap().get(name));
    }

    public List<Quest> searchQuests(String keyword) {
        if (keyword == null || keyword.isBlank()) return listAllQuests();
        String lower = keyword.toLowerCase();
        return knowledgeBaseService.getQuestMap().values().stream()
                .filter(q -> matches(q.getName(), lower) || matches(q.getType(), lower)
                        || matches(q.getLocation(), lower) || matches(q.getDescription(), lower))
                .collect(Collectors.toList());
    }

    public List<Quest> filterQuests(String type, String location) {
        return knowledgeBaseService.getQuestMap().values().stream()
                .filter(q -> type == null || type.isBlank() || matches(q.getType(), type))
                .filter(q -> location == null || location.isBlank() || matches(q.getLocation(), location))
                .collect(Collectors.toList());
    }

    public List<String> listAllQuestTypes() {
        return knowledgeBaseService.getQuestMap().values().stream()
                .map(Quest::getType).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    public Optional<YanyunEquipment> getEquipment(String name) {
        return Optional.ofNullable(knowledgeBaseService.getEquipmentMap().get(name));
    }

    public List<YanyunEquipment> searchEquipments(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return listAllEquipments();
        }
        String lower = keyword.toLowerCase();
        return knowledgeBaseService.getEquipmentMap().values().stream()
                .filter(e -> matches(e.getName(), lower)
                        || matches(e.getSlot(), lower)
                        || matches(e.getSetName(), lower))
                .collect(Collectors.toList());
    }

    public List<YanyunEquipment> filterEquipments(String slot, String rarity, String setName) {
        return knowledgeBaseService.getEquipmentMap().values().stream()
                .filter(e -> slot == null || slot.isBlank() || matches(e.getSlot(), slot))
                .filter(e -> rarity == null || rarity.isBlank() || matches(e.getRarity(), rarity))
                .filter(e -> setName == null || setName.isBlank() || matches(e.getSetName(), setName))
                .collect(Collectors.toList());
    }

    public List<String> listAllEquipmentSlots() {
        return knowledgeBaseService.getEquipmentMap().values().stream()
                .map(YanyunEquipment::getSlot)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> listAllEquipmentRarities() {
        return knowledgeBaseService.getEquipmentMap().values().stream()
                .map(YanyunEquipment::getRarity)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ========== 全局搜索 ==========

    public Map<String, List<?>> globalSearch(String keyword) {
        Map<String, List<?>> result = new HashMap<>();
        result.put("martialArts", searchMartialArts(keyword));
        result.put("heartMethods", searchHeartMethods(keyword));
        result.put("equipments", searchEquipments(keyword));
        return result;
    }

    // ========== 统计 ==========

    public Map<String, Integer> getStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("martialArtCount", knowledgeBaseService.getMartialArtMap().size());
        stats.put("heartMethodCount", knowledgeBaseService.getHeartMethodMap().size());
        stats.put("equipmentCount", knowledgeBaseService.getEquipmentMap().size());
        stats.put("skillCount", knowledgeBaseService.getSkillMap().size());
        stats.put("dungeonCount", knowledgeBaseService.getDungeonMap().size());
        stats.put("questCount", knowledgeBaseService.getQuestMap().size());
        stats.put("totalDocuments", knowledgeBaseService.getTotalDocs());
        return stats;
    }

    // ========== 工具方法 ==========

    private boolean matches(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword.toLowerCase());
    }
}
