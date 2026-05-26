package com.example.demo.service.wiki;

import com.example.demo.model.wiki.EquipmentInfo;
import com.example.demo.model.wiki.EquipmentType;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 装备内存数据库服务
 * 优先从 classpath 的 equipments.json 加载，不存在则使用内置数据并自动导出
 */
@Slf4j
@Service
public class EquipmentDatabaseService {

    private final Map<String, EquipmentInfo> equipmentMap = new LinkedHashMap<>();

    @PostConstruct
    public void init() {
        boolean loaded = loadFromJson();
        if (!loaded) {
            loadCoreEquipments();
            exportToJson();
        }
        log.info("[EquipDB] 装备数据库加载完成，共 {} 件装备", equipmentMap.size());
    }

    private boolean loadFromJson() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("equipments.json")) {
            if (is == null) return false;
            ObjectMapper mapper = new ObjectMapper();
            List<EquipmentInfo> equips = mapper.readValue(is, new TypeReference<>() {});
            equips.forEach(e -> equipmentMap.put(e.getName(), e));
            return !equipmentMap.isEmpty();
        } catch (Exception e) {
            log.warn("[EquipDB] 从 JSON 加载失败: {}", e.getMessage());
            return false;
        }
    }

    private void exportToJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File target = new File("src/main/resources/equipments.json");
            target.getParentFile().mkdirs();
            String json = mapper.writeValueAsString(listAll());
            Files.writeString(target.toPath(), json, StandardCharsets.UTF_8);
            log.info("[EquipDB] 已导出装备数据到 {}", target.getAbsolutePath());
        } catch (Exception e) {
            log.error("[EquipDB] 导出 JSON 失败: {}", e.getMessage());
        }
    }

    private void loadCoreEquipments() {
        addEquip("双联装127mm高平两用炮Mk12", EquipmentType.MAIN_GUN_DD, List.of("驱逐", "轻巡"), "炮击+15，装填+10", "科技箱/主线", "T0");
        addEquip("76mm火炮", EquipmentType.MAIN_GUN_DD, List.of("驱逐"), "极快射速", "科技箱", "T3");
        addEquip("B-13 双联装130mm主炮", EquipmentType.MAIN_GUN_DD, List.of("驱逐"), "炮击+20", "北联活动", "T0");
        addEquip("三联装152mm主炮(MK17)", EquipmentType.MAIN_GUN_CL, List.of("轻巡"), "炮击+25", "科技箱/主线", "T0");
        addEquip("试作型三联装152mm高平两用炮Mk17", EquipmentType.MAIN_GUN_CL, List.of("轻巡"), "炮击+30，防空+15", "科研", "T0");
        addEquip("双联装TbtsKC36式150mm主炮", EquipmentType.MAIN_GUN_CL, List.of("轻巡"), "炮击+22", "科技箱", "T0");
        addEquip("SKC28 150mm三连装炮", EquipmentType.MAIN_GUN_CL, List.of("轻巡"), "炮击+24", "铁血活动", "T0");
        addEquip("试作型三联装203mmSKC主炮", EquipmentType.MAIN_GUN_CA, List.of("重巡", "超巡"), "炮击+35", "科研", "T0");
        addEquip("双联装203mmSKC主炮", EquipmentType.MAIN_GUN_CA, List.of("重巡"), "炮击+30", "科技箱", "T0");
        addEquip("三联装203mm主炮改进型", EquipmentType.MAIN_GUN_CA, List.of("重巡"), "炮击+28", "科技箱", "T0");
        addEquip("试作型三联装234mm主炮", EquipmentType.MAIN_GUN_CA, List.of("重巡"), "炮击+38", "科研", "T0");
        addEquip("试作型三联装406mm/50主炮", EquipmentType.MAIN_GUN_BB, List.of("战列", "战巡", "超巡"), "炮击+50", "科研", "T0");
        addEquip("三联装406mm主炮Mk6", EquipmentType.MAIN_GUN_BB, List.of("战列", "战巡"), "炮击+45", "科技箱/主线", "T0");
        addEquip("双联装457mm主炮MkA", EquipmentType.MAIN_GUN_BB, List.of("战列", "战巡"), "炮击+55", "科研", "T0");
        addEquip("试作型双联装457mm主炮MkA", EquipmentType.MAIN_GUN_BB, List.of("战列", "战巡"), "炮击+58", "科研", "T0");
        addEquip("三联装381mm主炮Model1934", EquipmentType.MAIN_GUN_BB, List.of("战列", "战巡"), "炮击+48", "撒丁活动", "T0");
        addEquip("410mm连装炮(三式弹)", EquipmentType.MAIN_GUN_BB, List.of("战列", "战巡"), "炮击+42，点燃特化", "科技箱", "T0");
        addEquip("五联装533mm磁性鱼雷", EquipmentType.TORPEDO, List.of("驱逐", "轻巡", "重巡"), "雷击+35", "科技箱/主线", "T0");
        addEquip("四联装533mm磁性鱼雷", EquipmentType.TORPEDO, List.of("驱逐", "轻巡", "重巡"), "雷击+30", "科技箱", "T0");
        addEquip("五联装610mm鱼雷", EquipmentType.TORPEDO, List.of("驱逐", "轻巡", "重巡"), "雷击+40，无磁性", "科技箱", "T0");
        addEquip("四联装533mm鱼雷Mark IX", EquipmentType.TORPEDO, List.of("驱逐", "轻巡"), "雷击+32", "皇家活动", "T0");
        addEquip("双联装113mm高射炮", EquipmentType.ANTI_AIR, List.of("全部"), "防空+45", "科技箱/主线", "T0");
        addEquip("四联40mm博福斯对空机炮", EquipmentType.ANTI_AIR, List.of("全部"), "防空+40", "科技箱", "T0");
        addEquip("双联装134mm高炮(定时引信)", EquipmentType.ANTI_AIR, List.of("全部"), "防空+50，对海+10", "科研", "T0");
        addEquip("六联装40mm博福斯对空机炮", EquipmentType.ANTI_AIR, List.of("全部"), "防空+48", "科技箱", "T0");
        addEquip("F6F地狱猫(HVAR搭载型)", EquipmentType.FIGHTER, List.of("航母", "轻航"), "航空+25，对空+20", "科技箱", "T0");
        addEquip("F4U(VF-17海盗中队)", EquipmentType.FIGHTER, List.of("航母", "轻航"), "航空+28", "活动", "T0");
        addEquip("海大黄蜂", EquipmentType.FIGHTER, List.of("航母", "轻航"), "航空+30", "皇家活动", "T0");
        addEquip("烈风", EquipmentType.FIGHTER, List.of("航母", "轻航"), "航空+22", "科技箱", "T0");
        addEquip("试作舰载型FW-190 A-5", EquipmentType.FIGHTER, List.of("航母", "轻航"), "航空+32", "科研", "T0");
        addEquip("SB2C地狱俯冲者", EquipmentType.DIVE_BOMBER, List.of("航母", "轻航"), "航空+30，轰炸+25", "科技箱", "T0");
        addEquip("试作舰载型天雷", EquipmentType.DIVE_BOMBER, List.of("航母", "轻航"), "航空+45", "科研", "T0");
        addEquip("BTD-1毁灭者", EquipmentType.DIVE_BOMBER, List.of("航母", "轻航"), "航空+32", "科技箱", "T0");
        addEquip("彗星", EquipmentType.DIVE_BOMBER, List.of("航母", "轻航"), "航空+20", "科技箱", "T0");
        addEquip("天山改", EquipmentType.TORPEDO_BOMBER, List.of("航母", "轻航"), "航空+25，雷击+20", "科技箱", "T0");
        addEquip("梭鱼(831中队)", EquipmentType.TORPEDO_BOMBER, List.of("航母", "轻航"), "航空+28，减速", "皇家活动", "T0");
        addEquip("Ju-87 D-4", EquipmentType.TORPEDO_BOMBER, List.of("航母", "轻航"), "航空+30", "铁血活动", "T0");
        addEquip("流星", EquipmentType.TORPEDO_BOMBER, List.of("航母", "轻航"), "航空+35", "科研", "T0");
        addEquip("试作型彩云(舰攻型)", EquipmentType.TORPEDO_BOMBER, List.of("航母", "轻航"), "航空+38", "科研", "T0");
        addEquip("高性能舵机", EquipmentType.DEVICE, List.of("全部"), "机动+40，耐久+100", "核心商店", "T0");
        addEquip("维修工具", EquipmentType.DEVICE, List.of("全部"), "耐久+200，每15秒回血", "科技箱", "T0");
        addEquip("SG雷达", EquipmentType.DEVICE, List.of("全部"), "命中+35，机动+15", "科技箱/主线", "T0");
        addEquip("液压弹射装置", EquipmentType.DEVICE, List.of("航母", "轻航"), "航空+40，耐久+50", "科技箱", "T0");
        addEquip("航空副油箱", EquipmentType.DEVICE, List.of("航母", "轻航"), "航空+30，耐久+80", "科技箱", "T0");
        addEquip("火控雷达", EquipmentType.DEVICE, List.of("全部"), "命中+30，炮击+15", "科技箱", "T0");
        addEquip("防鱼雷隔舱", EquipmentType.DEVICE, List.of("全部"), "耐久+150，鱼雷减伤", "科技箱", "T0");
        addEquip("改良锅炉", EquipmentType.DEVICE, List.of("全部"), "耐久+100，航速+3", "科技箱", "T0");
        addEquip("链式装弹机", EquipmentType.DEVICE, List.of("全部"), "装填+30", "科技箱", "T0");
        addEquip("珍珠之泪", EquipmentType.DEVICE, List.of("全部"), "耐久+100，沉船回血", "核心商店", "T0");
        addEquip("小海狸中队队徽", EquipmentType.DEVICE, List.of("全部"), "航速+5，机动+20", "收藏", "T0");
        addEquip("灭火器", EquipmentType.DEVICE, List.of("全部"), "耐久+100，点燃减伤", "科技箱", "T0");
    }

    private void addEquip(String name, EquipmentType type, List<String> applicableTypes,
                          String mainStats, String obtainMethod, String tier) {
        EquipmentInfo equip = EquipmentInfo.builder()
                .name(name)
                .type(type)
                .applicableShipTypes(applicableTypes)
                .mainStats(mainStats)
                .obtainMethod(obtainMethod)
                .tier(tier)
                .wikiUrl(buildWikiUrl(name))
                .build();
        equipmentMap.put(name, equip);
    }

    private String buildWikiUrl(String name) {
        try {
            return "https://wiki.biligame.com/blhx/" +
                    java.net.URLEncoder.encode(name, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "https://wiki.biligame.com/blhx/" + name;
        }
    }

    public List<EquipmentInfo> listAll() {
        return new ArrayList<>(equipmentMap.values());
    }

    public Optional<EquipmentInfo> findByName(String name) {
        return Optional.ofNullable(equipmentMap.get(name));
    }

    public List<EquipmentInfo> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return listAll();
        String lower = keyword.toLowerCase();
        return equipmentMap.values().stream()
                .filter(e -> e.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<EquipmentInfo> findByType(EquipmentType type) {
        return equipmentMap.values().stream()
                .filter(e -> e.getType() == type)
                .collect(Collectors.toList());
    }

    public int count() {
        return equipmentMap.size();
    }
}
