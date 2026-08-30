package com.example.demo.service.wuthering;

import com.example.demo.model.wuthering.*;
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
 * 鸣潮共鸣者内存数据库服务
 * 优先从 classpath 的 resonators.json 加载，不存在则使用内置数据并自动导出
 */
@Slf4j
@Service
public class ResonatorDatabaseService {

    private final Map<String, ResonatorInfo> resonatorMap = new LinkedHashMap<>();

    @PostConstruct
    public void init() {
        boolean loaded = loadFromJson();
        if (!loaded) {
            loadCoreResonators();
            exportToJson();
        }
        log.info("[ResonatorDB] 角色数据库加载完成，共 {} 名共鸣者", resonatorMap.size());
    }

    private boolean loadFromJson() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("resonators.json")) {
            if (is == null) return false;
            ObjectMapper mapper = new ObjectMapper();
            List<ResonatorInfo> list = mapper.readValue(is, new TypeReference<>() {});
            list.forEach(r -> resonatorMap.put(r.getName(), r));
            return !resonatorMap.isEmpty();
        } catch (Exception e) {
            log.warn("[ResonatorDB] 从 JSON 加载失败: {}", e.getMessage());
            return false;
        }
    }

    private void exportToJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File target = new File("src/main/resources/resonators.json");
            target.getParentFile().mkdirs();
            String json = mapper.writeValueAsString(listAll());
            Files.writeString(target.toPath(), json, StandardCharsets.UTF_8);
            log.info("[ResonatorDB] 已导出角色数据到 {}", target.getAbsolutePath());
        } catch (Exception e) {
            log.error("[ResonatorDB] 导出 JSON 失败: {}", e.getMessage());
        }
    }

    private void loadCoreResonators() {
        // ===== 限定5星主C =====
        add("忌炎", Element.AERO, WeaponType.BROAD_BLADE, Role.MAIN_DPS, 5,
            "共鸣解放「破阵」: 化身青龙进行多段攻击，造成大量气动伤害", "气动长刃主C，共鸣解放爆发极高",
            "限定唤取", true);
        add("今汐", Element.SPECTRO, WeaponType.BROAD_BLADE, Role.MAIN_DPS, 5,
            "共鸣解放「逐光」: 召唤光龙进行范围打击，衍射伤害", "衍射长刃主C，目前版本顶级输出之一",
            "限定唤取", true);
        add("长离", Element.FUSION, WeaponType.SWORD, Role.MAIN_DPS, 5,
            "共鸣解放「焚烬」: 释放烈焰领域，持续热熔伤害", "热熔迅刀主C，操作上限高",
            "限定唤取", true);
        add("相里要", Element.ELECTRO, WeaponType.GAUNTLETS, Role.MAIN_DPS, 5,
            "共鸣解放「雷霆」: 汇聚雷电之力进行重击", "导电臂铠主C，活动可获取",
            "活动/限定唤取", true);
        add("椿", Element.HAVOC, WeaponType.SWORD, Role.MAIN_DPS, 5,
            "共鸣解放「红椿」: 双形态切换，湮灭伤害爆发", "湮灭迅刀主C，双形态机制独特",
            "限定唤取", true);
        add("珂莱塔", Element.GLACIO, WeaponType.PISTOLS, Role.MAIN_DPS, 5,
            "共鸣解放「霜华」: 连续射击附带冰爆效果", "冷凝佩枪主C，远程高爆发",
            "限定唤取", true);
        add("菲比", Element.SPECTRO, WeaponType.RECTIFIER, Role.MAIN_DPS, 5,
            "共鸣解放「圣光」: 释放大范围衍射能量", "衍射音感仪主C，兼具辅助能力",
            "限定唤取", true);

        // ===== 限定5星副C/辅助 =====
        add("吟霖", Element.ELECTRO, WeaponType.RECTIFIER, Role.SUB_DPS, 5,
            "共鸣解放「雷域」: 召唤雷电领域，协同攻击", "导电音感仪副C，后台协同输出",
            "限定唤取", true);
        add("折枝", Element.GLACIO, WeaponType.RECTIFIER, Role.SUB_DPS, 5,
            "共鸣解放「凝霜」: 画笔攻击，协同冷凝伤害", "冷凝音感仪副C，协同机制优秀",
            "限定唤取", true);
        add("守岸人", Element.SPECTRO, WeaponType.RECTIFIER, Role.HEALER, 5,
            "共鸣解放「庇护」: 全队回血+衍射增伤", "衍射音感仪治疗，目前最强奶妈",
            "限定唤取", true);
        add("洛可可", Element.HAVOC, WeaponType.GAUNTLETS, Role.SUPPORT, 5,
            "共鸣解放「暗影」: 提供湮灭增伤和协同", "湮灭臂铠辅助，增伤能力强",
            "限定唤取", true);
        add("布兰特", Element.FUSION, WeaponType.SWORD, Role.SUPPORT, 5,
            "共鸣解放「焰盾」: 提供护盾和热熔增伤", "热熔迅刀辅助，生存与增益兼顾",
            "限定唤取", true);

        // ===== 常驻5星 =====
        add("维里奈", Element.SPECTRO, WeaponType.RECTIFIER, Role.HEALER, 5,
            "共鸣解放「萌芽」: 全队持续回血+攻击加成", "衍射音感仪治疗，新手必练",
            "常驻唤取/新手自选", false);
        add("安可", Element.FUSION, WeaponType.RECTIFIER, Role.MAIN_DPS, 5,
            "共鸣解放「火焰弹」: 连续热熔弹丸攻击", "热熔音感仪主C，萌新手感好",
            "常驻唤取/新手自选", false);
        add("凌阳", Element.GLACIO, WeaponType.GAUNTLETS, Role.MAIN_DPS, 5,
            "共鸣解放「冰拳」: 连续冰属性拳击", "冷凝臂铠主C，打击感强",
            "常驻唤取/新手自选", false);
        add("鉴心", Element.AERO, WeaponType.BROAD_BLADE, Role.SUPPORT, 5,
            "共鸣解放「气旋」: 聚怪+气动增伤+护盾", "气动长刃辅助，聚怪护盾一体",
            "常驻唤取/新手自选", false);
        add("卡卡罗", Element.ELECTRO, WeaponType.BROAD_BLADE, Role.MAIN_DPS, 5,
            "共鸣解放「雷刃」: 雷电附魔斩击", "导电长刃主C，常驻输出担当",
            "常驻唤取/新手自选", false);

        // ===== 4星角色 =====
        add("白芷", Element.GLACIO, WeaponType.RECTIFIER, Role.HEALER, 4,
            "共鸣解放「回春」: 单体治疗+攻击提升", "冷凝音感仪治疗，维里奈下位",
            "常驻唤取", false);
        add("秧秧", Element.AERO, WeaponType.SWORD, Role.SUPPORT, 4,
            "共鸣解放「风息」: 充能效率提升+气动协同", "气动迅刀辅助，充能拐",
            "常驻唤取/主线获取", false);
        add("炽霞", Element.FUSION, WeaponType.PISTOLS, Role.SUB_DPS, 4,
            "共鸣解放「连射」: 连续热熔射击", "热熔佩枪副C，马小芳",
            "常驻唤取/主线获取", false);
        add("桃祈", Element.HAVOC, WeaponType.BROAD_BLADE, Role.SUB_DPS, 4,
            "共鸣解放「幽影」: 湮灭斩击+防御转化", "湮灭长刃副C",
            "常驻唤取", false);
        add("莫特斐", Element.FUSION, WeaponType.PISTOLS, Role.SUB_DPS, 4,
            "共鸣解放「龙息」: 热熔协同攻击", "热熔佩枪副C，协同机制",
            "常驻唤取", false);
        add("丹瑾", Element.HAVOC, WeaponType.SWORD, Role.SUB_DPS, 4,
            "共鸣解放「血刃」: 消耗生命提升湮灭伤害", "湮灭迅刀副C，烧血机制",
            "常驻唤取", false);
        add("渊武", Element.ELECTRO, WeaponType.GAUNTLETS, Role.SUPPORT, 4,
            "共鸣解放「雷盾」: 导电减抗+护盾", "导电臂铠辅助，减抗拐",
            "常驻唤取", false);
        add("釉瑚", Element.GLACIO, WeaponType.GAUNTLETS, Role.HEALER, 4,
            "共鸣解放「冰愈」: 治疗+冷凝协同", "冷凝臂铠治疗",
            "常驻唤取", false);
        add("灯灯", Element.ELECTRO, WeaponType.BROAD_BLADE, Role.SUB_DPS, 4,
            "共鸣解放「电光」: 导电协同输出", "导电长刃副C",
            "常驻唤取", false);
    }

    private void add(String name, Element element, WeaponType weaponType, Role role,
                     int rarity, String skillDesc, String roleDesc, String obtainMethod, boolean limited) {
        ResonatorInfo r = ResonatorInfo.builder()
                .name(name)
                .element(element)
                .weaponType(weaponType)
                .role(role)
                .rarity(rarity)
                .skillDesc(skillDesc)
                .roleDesc(roleDesc)
                .obtainMethod(obtainMethod)
                .limited(limited)
                .wikiUrl(buildWikiUrl(name))
                .build();
        resonatorMap.put(name, r);
    }

    private String buildWikiUrl(String name) {
        try {
            return "https://wiki.kurogames.com/wutheringwaves/" +
                    java.net.URLEncoder.encode(name, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "https://wiki.kurogames.com/wutheringwaves/" + name;
        }
    }

    public List<ResonatorInfo> listAll() {
        return new ArrayList<>(resonatorMap.values());
    }

    public Optional<ResonatorInfo> findByName(String name) {
        return Optional.ofNullable(resonatorMap.get(name));
    }

    public List<ResonatorInfo> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return listAll();
        String lower = keyword.toLowerCase();
        return resonatorMap.values().stream()
                .filter(r -> r.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<ResonatorInfo> query(ResonatorQuery query) {
        return resonatorMap.values().stream()
                .filter(r -> query.getKeyword() == null || r.getName().contains(query.getKeyword()))
                .filter(r -> query.getElement() == null || r.getElement() == query.getElement())
                .filter(r -> query.getWeaponType() == null || r.getWeaponType() == query.getWeaponType())
                .filter(r -> query.getRole() == null || r.getRole() == query.getRole())
                .filter(r -> query.getRarity() == null || r.getRarity() == query.getRarity())
                .filter(r -> query.getLimited() == null || r.isLimited() == query.getLimited())
                .sorted(getComparator(query.getSortBy()))
                .collect(Collectors.toList());
    }

    private Comparator<ResonatorInfo> getComparator(String sortBy) {
        return switch (sortBy) {
            case "name" -> Comparator.comparing(ResonatorInfo::getName);
            case "element" -> Comparator.comparing(ResonatorInfo::getElement);
            case "weaponType" -> Comparator.comparing(ResonatorInfo::getWeaponType);
            case "role" -> Comparator.comparing(ResonatorInfo::getRole);
            default -> Comparator.comparingInt((ResonatorInfo r) -> -r.getRarity());
        };
    }

    public List<ResonatorInfo> findByElement(Element element) {
        return resonatorMap.values().stream()
                .filter(r -> r.getElement() == element)
                .collect(Collectors.toList());
    }

    public List<ResonatorInfo> findByRole(Role role) {
        return resonatorMap.values().stream()
                .filter(r -> r.getRole() == role)
                .sorted((a, b) -> Integer.compare(b.getRarity(), a.getRarity()))
                .collect(Collectors.toList());
    }

    public int count() {
        return resonatorMap.size();
    }
}
