package com.example.demo.controller;

import com.example.demo.model.yanyun.HeartMethod;
import com.example.demo.model.yanyun.MartialArt;
import com.example.demo.model.yanyun.YanyunEquipment;
import com.example.demo.service.yanyun.YanyunCompareService;
import com.example.demo.service.yanyun.YanyunDatabaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 燕云十六声 WIKI 数据查询控制器
 * 提供武学、心法、装备的列表、详情、搜索、筛选
 */
@RestController
@RequestMapping("/yanyun")
@RequiredArgsConstructor
public class YanyunDataController {

    private final YanyunDatabaseService databaseService;
    private final YanyunCompareService compareService;

    // ========== 武学 ==========

    @GetMapping("/martial-arts")
    public Map<String, Object> listMartialArts(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "weaponType", required = false) String weaponType,
            @RequestParam(value = "faction", required = false) String faction,
            @RequestParam(value = "difficulty", required = false) String difficulty) {

        List<MartialArt> list;
        boolean hasFilter = (weaponType != null && !weaponType.isBlank())
                || (faction != null && !faction.isBlank())
                || (difficulty != null && !difficulty.isBlank());

        if (keyword != null && !keyword.isBlank()) {
            list = databaseService.searchMartialArts(keyword);
        } else if (hasFilter) {
            list = databaseService.filterMartialArts(weaponType, faction, difficulty);
        } else {
            list = databaseService.listAllMartialArts();
        }

        return success(Map.of(
                "list", list,
                "total", list.size(),
                "weaponTypes", databaseService.listAllWeaponTypes(),
                "factions", databaseService.listAllFactions()
        ));
    }

    @GetMapping("/martial-arts/{name}")
    public Map<String, Object> getMartialArtDetail(@PathVariable String name) {
        return databaseService.getMartialArt(name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到武学：" + name));
    }

    // ========== 心法 ==========

    @GetMapping("/heart-methods")
    public Map<String, Object> listHeartMethods(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "rarity", required = false) String rarity) {

        List<HeartMethod> list;
        boolean hasFilter = (type != null && !type.isBlank())
                || (rarity != null && !rarity.isBlank());

        if (keyword != null && !keyword.isBlank()) {
            list = databaseService.searchHeartMethods(keyword);
        } else if (hasFilter) {
            list = databaseService.filterHeartMethods(type, rarity);
        } else {
            list = databaseService.listAllHeartMethods();
        }

        return success(Map.of(
                "list", list,
                "total", list.size(),
                "types", databaseService.listAllHeartMethodTypes()
        ));
    }

    @GetMapping("/heart-methods/{name}")
    public Map<String, Object> getHeartMethodDetail(@PathVariable String name) {
        return databaseService.getHeartMethod(name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到心法：" + name));
    }

    // ========== 装备 ==========

    @GetMapping("/equipments")
    public Map<String, Object> listEquipments(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "slot", required = false) String slot,
            @RequestParam(value = "rarity", required = false) String rarity,
            @RequestParam(value = "setName", required = false) String setName) {

        List<YanyunEquipment> list;
        boolean hasFilter = (slot != null && !slot.isBlank())
                || (rarity != null && !rarity.isBlank())
                || (setName != null && !setName.isBlank());

        if (keyword != null && !keyword.isBlank()) {
            list = databaseService.searchEquipments(keyword);
        } else if (hasFilter) {
            list = databaseService.filterEquipments(slot, rarity, setName);
        } else {
            list = databaseService.listAllEquipments();
        }

        Map<String, Integer> scores = new HashMap<>();
        for (YanyunEquipment e : list) {
            scores.put(e.getName(), compareService.calculateScore(e));
        }

        return success(Map.of(
                "list", list,
                "total", list.size(),
                "slots", databaseService.listAllEquipmentSlots(),
                "rarities", databaseService.listAllEquipmentRarities(),
                "scores", scores
        ));
    }

    @GetMapping("/equipments/{name}")
    public Map<String, Object> getEquipmentDetail(@PathVariable String name) {
        return databaseService.getEquipment(name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到装备：" + name));
    }

    // ========== 奇术 ==========

    @GetMapping("/skills")
    public Map<String, Object> listSkills(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "category", required = false) String category) {

        List<com.example.demo.model.yanyun.Skill> list;
        boolean hasFilter = (type != null && !type.isBlank()) || (category != null && !category.isBlank());

        if (keyword != null && !keyword.isBlank()) {
            list = databaseService.searchSkills(keyword);
        } else if (hasFilter) {
            list = databaseService.filterSkills(type, category);
        } else {
            list = databaseService.listAllSkills();
        }

        return success(Map.of(
                "list", list,
                "total", list.size(),
                "types", databaseService.listAllSkillTypes(),
                "categories", databaseService.listAllSkillCategories()
        ));
    }

    @GetMapping("/skills/{name}")
    public Map<String, Object> getSkillDetail(@PathVariable String name) {
        return databaseService.getSkill(name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到奇术：" + name));
    }

    // ========== 副本 ==========

    @GetMapping("/dungeons")
    public Map<String, Object> listDungeons(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "difficulty", required = false) String difficulty) {

        List<com.example.demo.model.yanyun.Dungeon> list;
        boolean hasFilter = (type != null && !type.isBlank()) || (difficulty != null && !difficulty.isBlank());

        if (keyword != null && !keyword.isBlank()) {
            list = databaseService.searchDungeons(keyword);
        } else if (hasFilter) {
            list = databaseService.filterDungeons(type, difficulty);
        } else {
            list = databaseService.listAllDungeons();
        }

        return success(Map.of(
                "list", list,
                "total", list.size(),
                "types", databaseService.listAllDungeonTypes()
        ));
    }

    @GetMapping("/dungeons/{name}")
    public Map<String, Object> getDungeonDetail(@PathVariable String name) {
        return databaseService.getDungeon(name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到副本：" + name));
    }

    // ========== 任务 ==========

    @GetMapping("/quests")
    public Map<String, Object> listQuests(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "location", required = false) String location) {

        List<com.example.demo.model.yanyun.Quest> list;
        boolean hasFilter = (type != null && !type.isBlank()) || (location != null && !location.isBlank());

        if (keyword != null && !keyword.isBlank()) {
            list = databaseService.searchQuests(keyword);
        } else if (hasFilter) {
            list = databaseService.filterQuests(type, location);
        } else {
            list = databaseService.listAllQuests();
        }

        return success(Map.of(
                "list", list,
                "total", list.size(),
                "types", databaseService.listAllQuestTypes()
        ));
    }

    @GetMapping("/quests/{name}")
    public Map<String, Object> getQuestDetail(@PathVariable String name) {
        return databaseService.getQuest(name)
                .map(data -> success(Map.of("detail", data)))
                .orElseGet(() -> error("未找到任务：" + name));
    }

    // ========== 全局搜索 ==========

    @GetMapping("/search")
    public Map<String, Object> globalSearch(@RequestParam("keyword") String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return error("搜索关键词不能为空");
        }
        Map<String, ?> results = databaseService.globalSearch(keyword);
        int total = ((List<?>) results.get("martialArts")).size()
                + ((List<?>) results.get("heartMethods")).size()
                + ((List<?>) results.get("equipments")).size();

        Map<String, Object> data = new HashMap<>(results);
        data.put("total", total);
        return success(data);
    }

    // ========== 响应辅助方法 ==========

    private Map<String, Object> success() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }

    private Map<String, Object> success(Object data) {
        Map<String, Object> result = success();
        result.put("data", data);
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
