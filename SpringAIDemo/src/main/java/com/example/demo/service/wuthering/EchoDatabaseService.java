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
 * 鸣潮声骸套装 / 武器 内存数据库服务
 * 优先从 classpath 的 echoes.json 加载，不存在则使用内置数据并自动导出
 */
@Slf4j
@Service
public class EchoDatabaseService {

    private final Map<String, EchoSetInfo> echoMap = new LinkedHashMap<>();

    @PostConstruct
    public void init() {
        boolean loaded = loadFromJson();
        if (!loaded) {
            loadCoreEchoes();
            exportToJson();
        }
        log.info("[EchoDB] 声骸/武器数据库加载完成，共 {} 件", echoMap.size());
    }

    private boolean loadFromJson() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("echoes.json")) {
            if (is == null) return false;
            ObjectMapper mapper = new ObjectMapper();
            List<EchoSetInfo> list = mapper.readValue(is, new TypeReference<>() {});
            list.forEach(e -> echoMap.put(e.getName(), e));
            return !echoMap.isEmpty();
        } catch (Exception e) {
            log.warn("[EchoDB] 从 JSON 加载失败: {}", e.getMessage());
            return false;
        }
    }

    private void exportToJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File target = new File("src/main/resources/echoes.json");
            target.getParentFile().mkdirs();
            String json = mapper.writeValueAsString(listAll());
            Files.writeString(target.toPath(), json, StandardCharsets.UTF_8);
            log.info("[EchoDB] 已导出声骸/武器数据到 {}", target.getAbsolutePath());
        } catch (Exception e) {
            log.error("[EchoDB] 导出 JSON 失败: {}", e.getMessage());
        }
    }

    private void loadCoreEchoes() {
        // ===== 声骸套装 =====
        addEcho("沉日劫明", EchoType.ECHO_SET, Element.HAVOC,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "湮灭伤害加成", "2件:湮灭伤害+10%；5件:普攻/重击后湮灭伤害+7.5%，可叠加4层",
                "无音区/大世界掉落", "T0");
        addEcho("熔山裂谷", EchoType.ECHO_SET, Element.FUSION,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "热熔伤害加成", "2件:热熔伤害+10%；5件:共鸣技能伤害+30%，退场后效果转移",
                "无音区/大世界掉落", "T0");
        addEcho("彻响冥雷", EchoType.ECHO_SET, Element.ELECTRO,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "导电伤害加成", "2件:导电伤害+10%；5件:重击命中后导电伤害+15%，可叠加2层",
                "无音区/大世界掉落", "T0");
        addEcho("凝夜白霜", EchoType.ECHO_SET, Element.GLACIO,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "冷凝伤害加成", "2件:冷凝伤害+10%；5件:普攻/重击后冷凝伤害+10%，可叠加3层",
                "无音区/大世界掉落", "T0");
        addEcho("浮星祛暗", EchoType.ECHO_SET, Element.SPECTRO,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "衍射伤害加成", "2件:衍射伤害+10%；5件:变奏技能后衍射伤害+30%，持续15秒",
                "无音区/大世界掉落", "T0");
        addEcho("啸谷长风", EchoType.ECHO_SET, Element.AERO,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "气动伤害加成", "2件:气动伤害+10%；5件:共鸣解放后气动伤害+30%，持续15秒",
                "无音区/大世界掉落", "T0");
        addEcho("隐世回音", EchoType.ECHO_SET, null,
                List.of(Role.HEALER),
                "治疗效果加成", "2件:治疗效果+10%；5件:治疗队友时攻击+15%，持续10秒",
                "无音区/大世界掉落", "T0");
        addEcho("不绝余音", EchoType.ECHO_SET, null,
                List.of(Role.SUPPORT, Role.HEALER),
                "共鸣效率加成", "2件:共鸣效率+10%；5件:离场时下一个角色攻击+22.5%，持续15秒",
                "无音区/大世界掉落", "T1");
        addEcho("轻云出月", EchoType.ECHO_SET, null,
                List.of(Role.SUPPORT, Role.SUB_DPS),
                "协同攻击加成", "2件:共鸣技能伤害+10%；5件:使用延奏技能后下一个角色共鸣解放伤害+22.5%",
                "无音区/大世界掉落", "T1");
        addEcho("凌冽决断之心", EchoType.ECHO_SET, Element.GLACIO,
                List.of(Role.MAIN_DPS),
                "冷凝伤害+普攻加成", "2件:冷凝伤害+10%；5件:普攻和重击暴击率+10%，冷凝伤害+20%",
                "无音区/大世界掉落", "T0");
        addEcho("无惧浪涛之勇", EchoType.ECHO_SET, Element.FUSION,
                List.of(Role.MAIN_DPS),
                "热熔伤害+共鸣效率", "2件:热熔伤害+10%；5件:共鸣效率+20%，热熔伤害+15%",
                "无音区/大世界掉落", "T0");

        // ===== 长刃武器 =====
        addEcho("浩境粼光", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "攻击+攻击百分比", "释放共鸣解放后攻击提升，可叠加",
                "常驻唤取", "T1");
        addEcho("苍鳞千嶂", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS),
                "暴击伤害+攻击百分比", "忌炎专武，施放变奏技能后气动伤害+",
                "限定唤取", "T0");
        addEcho("时和岁稔", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS),
                "暴击率+攻击百分比", "今汐专武，施放共鸣技能后衍射伤害+",
                "限定唤取", "T0");
        addEcho("冬风裁雪", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "攻击+共鸣效率", "4星活动武器，施放共鸣解放后攻击提升",
                "活动获取", "T2");

        // ===== 迅刀武器 =====
        addEcho("千古洑流", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "暴击率+共鸣效率", "常驻5星迅刀，共鸣效率提升",
                "常驻唤取", "T1");
        addEcho("赫奕流明", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS),
                "暴击伤害+攻击百分比", "长离专武，热熔伤害加成",
                "限定唤取", "T0");
        addEcho("血誓盟约", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS),
                "暴击率+湮灭伤害", "椿专武，湮灭伤害加成",
                "限定唤取", "T0");
        addEcho("飞景", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "攻击+普攻加成", "大月卡4星迅刀，普攻伤害提升",
                "先约电台", "T2");

        // ===== 佩枪武器 =====
        addEcho("停驻之烟", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "暴击率+共鸣效率", "常驻5星佩枪，施放变奏技能后攻击提升",
                "常驻唤取", "T1");
        addEcho("死与舞", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS),
                "暴击伤害+冷凝伤害", "珂莱塔专武，冷凝伤害加成",
                "限定唤取", "T0");
        addEcho("无眠烈火", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "攻击+共鸣技能加成", "4星常驻佩枪，共鸣技能伤害提升",
                "常驻唤取", "T2");

        // ===== 臂铠武器 =====
        addEcho("擎渊怒涛", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS),
                "攻击+共鸣技能加成", "常驻5星臂铠，共鸣技能伤害提升",
                "常驻唤取", "T1");
        addEcho("悲喜剧", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS),
                "暴击率+导电伤害", "5星限定臂铠",
                "限定唤取", "T0");
        addEcho("金掌", EchoType.WEAPON, null,
                List.of(Role.SUPPORT, Role.HEALER),
                "攻击+治疗加成", "4星常驻臂铠，治疗效果提升",
                "常驻唤取", "T2");

        // ===== 音感仪武器 =====
        addEcho("漪澜浮录", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUB_DPS, Role.HEALER),
                "攻击+共鸣效率", "常驻5星音感仪，共鸣效率提升",
                "常驻唤取", "T1");
        addEcho("掣傀之手", EchoType.WEAPON, null,
                List.of(Role.SUB_DPS),
                "暴击率+攻击百分比", "吟霖专武，导电伤害加成",
                "限定唤取", "T0");
        addEcho("星序协响", EchoType.WEAPON, null,
                List.of(Role.HEALER, Role.SUPPORT),
                "攻击+治疗加成", "守岸人专武，治疗效果+共鸣效率",
                "限定唤取", "T0");
        addEcho("和光回唱", EchoType.WEAPON, null,
                List.of(Role.MAIN_DPS, Role.SUPPORT),
                "暴击伤害+衍射伤害", "菲比专武，衍射伤害加成",
                "限定唤取", "T0");
        addEcho("奇幻变奏", EchoType.WEAPON, null,
                List.of(Role.HEALER, Role.SUPPORT),
                "共鸣效率+攻击", "4星常驻音感仪，共鸣效率提升",
                "常驻唤取", "T1");
    }

    private void addEcho(String name, EchoType type, Element element,
                         List<Role> suitRoles, String mainStats, String setBonus,
                         String obtainMethod, String tier) {
        EchoSetInfo e = EchoSetInfo.builder()
                .name(name)
                .type(type)
                .element(element)
                .suitRoles(suitRoles)
                .mainStats(mainStats)
                .setBonus(setBonus)
                .obtainMethod(obtainMethod)
                .tier(tier)
                .wikiUrl(buildWikiUrl(name))
                .build();
        echoMap.put(name, e);
    }

    private String buildWikiUrl(String name) {
        try {
            return "https://wiki.kurogames.com/wutheringwaves/" +
                    java.net.URLEncoder.encode(name, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "https://wiki.kurogames.com/wutheringwaves/" + name;
        }
    }

    public List<EchoSetInfo> listAll() {
        return new ArrayList<>(echoMap.values());
    }

    public Optional<EchoSetInfo> findByName(String name) {
        return Optional.ofNullable(echoMap.get(name));
    }

    public List<EchoSetInfo> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return listAll();
        String lower = keyword.toLowerCase();
        return echoMap.values().stream()
                .filter(e -> e.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<EchoSetInfo> findByType(EchoType type) {
        return echoMap.values().stream()
                .filter(e -> e.getType() == type)
                .collect(Collectors.toList());
    }

    public List<EchoSetInfo> findSuitsFor(Element element, Role role) {
        return echoMap.values().stream()
                .filter(e -> e.getType() == EchoType.ECHO_SET)
                .filter(e -> e.getElement() == null || e.getElement() == element)
                .filter(e -> e.getSuitRoles() == null || e.getSuitRoles().contains(role))
                .sorted((a, b) -> tierValue(b.getTier()) - tierValue(a.getTier()))
                .collect(Collectors.toList());
    }

    public List<EchoSetInfo> findWeaponsFor(WeaponType weaponType) {
        // 武器不严格按武器类型过滤（因为数据中未存储武器类型），按 tier 排序返回所有武器
        return echoMap.values().stream()
                .filter(e -> e.getType() == EchoType.WEAPON)
                .sorted((a, b) -> tierValue(b.getTier()) - tierValue(a.getTier()))
                .collect(Collectors.toList());
    }

    private int tierValue(String tier) {
        if (tier == null) return 0;
        return switch (tier) {
            case "T0" -> 3;
            case "T1" -> 2;
            case "T2" -> 1;
            default -> 0;
        };
    }

    public int count() {
        return echoMap.size();
    }

    public int countByType(EchoType type) {
        return (int) echoMap.values().stream().filter(e -> e.getType() == type).count();
    }
}
