package com.example.demo.controller;

import com.example.demo.model.wiki.*;
import com.example.demo.service.wiki.EquipmentDatabaseService;
import com.example.demo.service.wiki.ShipDatabaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

/**
 * WIKI 数据查询控制器
 * 提供舰船图鉴、装备图鉴等数据查询接口
 */
@RestController
@RequestMapping("/azur-lane")
@RequiredArgsConstructor
public class WikiDataController {

    private final ShipDatabaseService shipDatabaseService;
    private final EquipmentDatabaseService equipmentDatabaseService;

    // ==================== 舰船接口 ====================

    /**
     * 舰船列表查询（支持筛选和搜索）
     */
    @GetMapping("/ships")
    public Map<String, Object> listShips(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "faction", required = false) String faction,
            @RequestParam(value = "rarity", required = false) String rarity,
            @RequestParam(value = "buildable", required = false) Boolean buildable,
            @RequestParam(value = "sortBy", defaultValue = "rarity") String sortBy) {

        ShipQuery query = new ShipQuery();
        query.setKeyword(keyword);
        query.setType(ShipType.fromDisplayName(type));
        query.setFaction(ShipFaction.fromDisplayName(faction));
        ShipRarity shipRarity = ShipRarity.fromDisplayName(rarity);
        if (shipRarity == null) {
            shipRarity = ShipRarity.fromShortName(rarity);
        }
        query.setRarity(shipRarity);
        query.setBuildable(buildable);
        query.setSortBy(sortBy);

        List<ShipInfo> ships = shipDatabaseService.query(query);
        return ok(Map.of("ships", ships, "total", ships.size(), "query", query));
    }

    /**
     * 单舰详情
     */
    @GetMapping("/ships/{name}")
    public Map<String, Object> getShipDetail(@PathVariable String name) {
        Optional<ShipInfo> shipOpt = shipDatabaseService.findByName(name);
        return shipOpt.map(this::ok).orElseGet(() -> fail("未找到舰船：" + name));
    }

    /**
     * 舰船类型枚举
     */
    @GetMapping("/ships/types")
    public Map<String, Object> listShipTypes() {
        List<Map<String, String>> types = new ArrayList<>();
        for (ShipType t : ShipType.values()) {
            if (t != ShipType.UNKNOWN) {
                types.add(Map.of("code", t.name(), "displayName", t.getDisplayName(), "position", t.getPosition()));
            }
        }
        return ok(types);
    }

    /**
     * 舰船阵营枚举
     */
    @GetMapping("/ships/factions")
    public Map<String, Object> listShipFactions() {
        List<Map<String, String>> factions = new ArrayList<>();
        for (ShipFaction f : ShipFaction.values()) {
            if (f != ShipFaction.UNKNOWN && f != ShipFaction.OTHER) {
                factions.add(Map.of("code", f.name(), "displayName", f.getDisplayName()));
            }
        }
        return ok(factions);
    }

    /**
     * 舰船稀有度枚举
     */
    @GetMapping("/ships/rarities")
    public Map<String, Object> listShipRarities() {
        List<Map<String, Object>> rarities = new ArrayList<>();
        for (ShipRarity r : ShipRarity.values()) {
            if (r != ShipRarity.UNKNOWN) {
                rarities.add(Map.of(
                        "code", r.name(),
                        "displayName", r.getDisplayName(),
                        "shortName", r.getShortName(),
                        "colorHex", r.getColorHex(),
                        "tier", r.getTier()
                ));
            }
        }
        return ok(rarities);
    }

    // ==================== 装备接口 ====================

    /**
     * 装备列表查询
     */
    @GetMapping("/equipments")
    public Map<String, Object> listEquipments(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type) {

        List<EquipmentInfo> equipments;
        if (type != null && !type.isBlank()) {
            EquipmentType et = EquipmentType.fromDisplayName(type);
            equipments = equipmentDatabaseService.findByType(et);
        } else if (keyword != null && !keyword.isBlank()) {
            equipments = equipmentDatabaseService.search(keyword);
        } else {
            equipments = equipmentDatabaseService.listAll();
        }
        return ok(Map.of("equipments", equipments, "total", equipments.size()));
    }

    /**
     * 单装备详情
     */
    @GetMapping("/equipments/{name}")
    public Map<String, Object> getEquipmentDetail(@PathVariable String name) {
        Optional<EquipmentInfo> equipOpt = equipmentDatabaseService.findByName(name);
        return equipOpt.map(this::ok).orElseGet(() -> fail("未找到装备：" + name));
    }

    /**
     * 装备类型枚举
     */
    @GetMapping("/equipments/types")
    public Map<String, Object> listEquipmentTypes() {
        List<Map<String, String>> types = new ArrayList<>();
        for (EquipmentType t : EquipmentType.values()) {
            if (t != EquipmentType.UNKNOWN) {
                types.add(Map.of("code", t.name(), "displayName", t.getDisplayName(), "category", t.getCategory()));
            }
        }
        return ok(types);
    }

    // ==================== 统计接口 ====================

    /**
     * 数据库统计
     */
    @GetMapping("/wiki-data/stats")
    public Map<String, Object> getStats() {
        return ok(Map.of(
                "shipCount", shipDatabaseService.count(),
                "equipmentCount", equipmentDatabaseService.count()
        ));
    }

    // ==================== 通用响应构造 ====================

    private Map<String, Object> ok(Object data) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", data);
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }

    private Map<String, Object> fail(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("error", message);
        result.put("timestamp", Instant.now().toEpochMilli());
        return result;
    }
}
