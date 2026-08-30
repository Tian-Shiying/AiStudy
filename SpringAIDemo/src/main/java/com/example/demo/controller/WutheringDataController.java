package com.example.demo.controller;

import com.example.demo.model.wuthering.*;
import com.example.demo.service.wuthering.EchoDatabaseService;
import com.example.demo.service.wuthering.ResonatorDatabaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

/**
 * 鸣潮数据查询控制器
 * 提供角色图鉴、声骸/武器图鉴等数据查询接口
 */
@RestController
@RequestMapping("/wuthering")
@RequiredArgsConstructor
public class WutheringDataController {

    private final ResonatorDatabaseService resonatorDb;
    private final EchoDatabaseService echoDb;

    // ==================== 角色接口 ====================

    @GetMapping("/resonators")
    public Map<String, Object> listResonators(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "element", required = false) String element,
            @RequestParam(value = "weaponType", required = false) String weaponType,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "rarity", required = false) Integer rarity,
            @RequestParam(value = "limited", required = false) Boolean limited,
            @RequestParam(value = "sortBy", defaultValue = "rarity") String sortBy) {

        ResonatorQuery query = new ResonatorQuery();
        query.setKeyword(keyword);
        query.setElement(Element.fromDisplayName(element));
        query.setWeaponType(WeaponType.fromDisplayName(weaponType));
        query.setRole(Role.fromDisplayName(role));
        query.setRarity(rarity);
        query.setLimited(limited);
        query.setSortBy(sortBy);

        List<ResonatorInfo> list = resonatorDb.query(query);
        return ok(Map.of("resonators", list, "total", list.size(), "query", query));
    }

    @GetMapping("/resonators/{name}")
    public Map<String, Object> getResonatorDetail(@PathVariable String name) {
        Optional<ResonatorInfo> opt = resonatorDb.findByName(name);
        return opt.map(this::ok).orElseGet(() -> fail("未找到角色：" + name));
    }

    @GetMapping("/resonators/elements")
    public Map<String, Object> listElements() {
        List<Map<String, String>> list = new ArrayList<>();
        for (Element e : Element.values()) {
            if (e != Element.UNKNOWN) {
                list.add(Map.of("code", e.name(), "displayName", e.getDisplayName()));
            }
        }
        return ok(list);
    }

    @GetMapping("/resonators/weapon-types")
    public Map<String, Object> listWeaponTypes() {
        List<Map<String, String>> list = new ArrayList<>();
        for (WeaponType t : WeaponType.values()) {
            if (t != WeaponType.UNKNOWN) {
                list.add(Map.of("code", t.name(), "displayName", t.getDisplayName()));
            }
        }
        return ok(list);
    }

    @GetMapping("/resonators/roles")
    public Map<String, Object> listRoles() {
        List<Map<String, String>> list = new ArrayList<>();
        for (Role r : Role.values()) {
            if (r != Role.UNKNOWN) {
                list.add(Map.of("code", r.name(), "displayName", r.getDisplayName(), "desc", r.getDesc()));
            }
        }
        return ok(list);
    }

    // ==================== 声骸/武器接口 ====================

    @GetMapping("/echoes")
    public Map<String, Object> listEchoes(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type) {

        List<EchoSetInfo> list;
        if (type != null && !type.isBlank()) {
            EchoType et = EchoType.fromDisplayName(type);
            list = echoDb.findByType(et);
        } else if (keyword != null && !keyword.isBlank()) {
            list = echoDb.search(keyword);
        } else {
            list = echoDb.listAll();
        }
        return ok(Map.of("echoes", list, "total", list.size()));
    }

    @GetMapping("/echoes/{name}")
    public Map<String, Object> getEchoDetail(@PathVariable String name) {
        Optional<EchoSetInfo> opt = echoDb.findByName(name);
        return opt.map(this::ok).orElseGet(() -> fail("未找到装备：" + name));
    }

    @GetMapping("/echoes/types")
    public Map<String, Object> listEchoTypes() {
        List<Map<String, String>> list = new ArrayList<>();
        for (EchoType t : EchoType.values()) {
            if (t != EchoType.UNKNOWN) {
                list.add(Map.of("code", t.name(), "displayName", t.getDisplayName()));
            }
        }
        return ok(list);
    }

    // ==================== 统计接口 ====================

    @GetMapping("/wiki-data/stats")
    public Map<String, Object> getStats() {
        return ok(Map.of(
                "resonatorCount", resonatorDb.count(),
                "echoSetCount", echoDb.countByType(EchoType.ECHO_SET),
                "weaponCount", echoDb.countByType(EchoType.WEAPON)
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
