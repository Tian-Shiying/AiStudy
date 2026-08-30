package com.example.demo.service.wuthering;

import com.example.demo.model.wuthering.*;
import com.example.demo.service.common.SceneBasedRecommendationEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 鸣潮3人配队推荐服务
 * 基于规则和内置知识推荐队伍编成
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeamBuildService implements SceneBasedRecommendationEngine<String, TeamRecommendation> {

    private final ResonatorDatabaseService resonatorDb;

    @Override
    public TeamRecommendation recommend(String scene) {
        return switch (scene != null ? scene.toLowerCase() : "general") {
            case "abyss", "tower", "deep" -> recommendAbyss();
            case "boss", "bossfight" -> recommendBoss();
            case "explore", "openworld", "world" -> recommendExplore();
            default -> recommendGeneral();
        };
    }

    @Override
    public List<String> getSupportedScenes() {
        return List.of("general", "abyss", "boss", "explore");
    }

    /**
     * 通用推图编队（1主C + 1副C/辅助 + 1治疗）
     */
    private TeamRecommendation recommendGeneral() {
        List<ResonatorInfo> members = new ArrayList<>();

        ResonatorInfo mainDps = pickOne(findByRole(Role.MAIN_DPS), 0);
        ResonatorInfo subDps = pickOne(findByRole(Role.SUB_DPS), 0);
        ResonatorInfo healer = pickOne(findByRole(Role.HEALER), 0);

        // 如果没有治疗，用辅助代替
        if (healer == null) {
            healer = pickOne(findByRole(Role.SUPPORT), 0);
        }
        // 如果副C没有，用辅助代替
        if (subDps == null) {
            subDps = pickOne(findByRole(Role.SUPPORT), 1);
        }

        members.add(mainDps);
        members.add(subDps);
        members.add(healer);

        String elementResonance = analyzeElementResonance(members);
        String weaponResonance = analyzeWeaponResonance(members);

        return TeamRecommendation.builder()
                .name("通用推图编队")
                .scene("general")
                .sceneDesc("适合主线推图、日常副本和大世界探索，攻守兼备")
                .members(members)
                .mainDps(mainDps)
                .subDps(subDps)
                .support(healer)
                .echoTips(List.of(
                        "主C优先选择对应属性声骸套装（T0级别）",
                        "治疗角色优先「隐世回音」套装或「不绝余音」",
                        "副C/辅助可选择「轻云出月」提供增益",
                        "武器优先5星，4星大月卡/锻造武器可作为替代"
                ))
                .strategy("通用编队以稳定输出和生存为核心。主C负责主要伤害输出，" +
                        "副C提供协同伤害和元素反应，治疗保障全队生存。" +
                        "注意利用变奏技能（QTE）进行角色切换，最大化输出效率。")
                .elementResonance(elementResonance)
                .weaponResonance(weaponResonance)
                .build();
    }

    /**
     * 深境/逆境编队（极限输出）
     */
    private TeamRecommendation recommendAbyss() {
        List<ResonatorInfo> members = new ArrayList<>();

        ResonatorInfo mainDps = pickOne(findByRole(Role.MAIN_DPS), 0);
        ResonatorInfo subDps = pickOne(findByRole(Role.SUB_DPS), 0);
        ResonatorInfo support = pickOne(findByRole(Role.SUPPORT), 0);

        // 如果没有辅助，用第二个副C
        if (support == null) {
            support = pickOne(findByRole(Role.SUB_DPS), 1);
        }
        // 如果还没有，用治疗
        if (support == null) {
            support = pickOne(findByRole(Role.HEALER), 0);
        }

        members.add(mainDps);
        members.add(subDps);
        members.add(support);

        String elementResonance = analyzeElementResonance(members);
        String weaponResonance = analyzeWeaponResonance(members);

        return TeamRecommendation.builder()
                .name("深境逆境编队")
                .scene("abyss")
                .sceneDesc("适合逆境深塔、高难度副本，追求极限输出")
                .members(members)
                .mainDps(mainDps)
                .subDps(subDps)
                .support(support)
                .echoTips(List.of(
                        "主C全T0声骸套装，优先暴击/爆伤主词条",
                        "副C选择「轻云出月」或对应属性套装",
                        "辅助/减抗位优先充能效率",
                        "全队武器优先5星，4星选大月卡武器",
                        "注意深境的buff机制，选择对应属性角色有加成"
                ))
                .strategy("深境编队追求极限输出。双C位（主C+副C）保证伤害，辅助位提供增伤/减抗。" +
                        "利用变奏技能快速切换，保持场上一直有角色在输出。" +
                        "注意深境每层的属性buff，选择对应属性角色可大幅提升效率。")
                .elementResonance(elementResonance)
                .weaponResonance(weaponResonance)
                .build();
    }

    /**
     * BOSS战编队（主C + 减抗辅助 + 治疗）
     */
    private TeamRecommendation recommendBoss() {
        List<ResonatorInfo> members = new ArrayList<>();

        ResonatorInfo mainDps = pickOne(findByRole(Role.MAIN_DPS), 0);
        ResonatorInfo support = pickOne(findByRole(Role.SUPPORT), 0);
        ResonatorInfo healer = pickOne(findByRole(Role.HEALER), 0);

        if (support == null) {
            support = pickOne(findByRole(Role.SUB_DPS), 0);
        }
        if (healer == null) {
            healer = pickOne(findByRole(Role.SUPPORT), 1);
        }

        members.add(mainDps);
        members.add(support);
        members.add(healer);

        String elementResonance = analyzeElementResonance(members);
        String weaponResonance = analyzeWeaponResonance(members);

        return TeamRecommendation.builder()
                .name("BOSS战编队")
                .scene("boss")
                .sceneDesc("适合全息战略、周本BOSS等单体高难战斗")
                .members(members)
                .mainDps(mainDps)
                .subDps(support)
                .support(healer)
                .echoTips(List.of(
                        "主C优先对应属性T0声骸，4费声骸选BOSS声骸",
                        "辅助带减抗/增伤套装，如「不绝余音」",
                        "治疗优先「隐世回音」，保证全队续航",
                        "注意BOSS机制，部分BOSS有属性抗性"
                ))
                .strategy("BOSS战需要持续稳定的输出和良好的生存能力。" +
                        "主C专注于输出，辅助提供减抗和增益，治疗保证容错。" +
                        "熟悉BOSS的攻击模式，利用闪避反击和协奏反击打出额外伤害。")
                .elementResonance(elementResonance)
                .weaponResonance(weaponResonance)
                .build();
    }

    /**
     * 大世界探索编队（兼顾跑图和解密）
     */
    private TeamRecommendation recommendExplore() {
        List<ResonatorInfo> members = new ArrayList<>();

        ResonatorInfo mainDps = pickOne(findByRole(Role.MAIN_DPS), 1);
        ResonatorInfo healer = pickOne(findByRole(Role.HEALER), 0);
        ResonatorInfo support = pickOne(findByRole(Role.SUPPORT), 0);

        if (healer == null) healer = pickOne(findByRole(Role.MAIN_DPS), 2);
        if (support == null) support = pickOne(findByRole(Role.SUB_DPS), 0);

        members.add(mainDps);
        members.add(healer);
        members.add(support);

        String elementResonance = analyzeElementResonance(members);
        String weaponResonance = analyzeWeaponResonance(members);

        return TeamRecommendation.builder()
                .name("大世界探索编队")
                .scene("explore")
                .sceneDesc("适合日常跑图、收集、解密，兼顾效率和舒适")
                .members(members)
                .mainDps(mainDps)
                .subDps(support)
                .support(healer)
                .echoTips(List.of(
                        "探索不需要极限输出，4星声骸即可",
                        "治疗角色保证续航，减少回据点次数",
                        "不同属性角色可应对不同解密需求",
                        "速刷怪推荐范围伤害型角色"
                ))
                .strategy("大世界探索以舒适为主。选择你最喜欢操作的角色作为主C，" +
                        "搭配治疗和辅助保证续航。不同属性可以应对各种环境机关和解密。" +
                        "不需要追求极限配队，顺手最重要。")
                .elementResonance(elementResonance)
                .weaponResonance(weaponResonance)
                .build();
    }

    // ==================== 辅助方法 ====================

    private List<ResonatorInfo> findByRole(Role role) {
        return resonatorDb.findByRole(role);
    }

    private ResonatorInfo pickOne(List<ResonatorInfo> list, int index) {
        if (list == null || list.isEmpty()) return null;
        return list.get(Math.min(index, list.size() - 1));
    }

    private String analyzeElementResonance(List<ResonatorInfo> members) {
        if (members == null || members.size() < 2) return "队伍人数不足，无法触发共鸣";

        // 统计各属性人数
        var elementCounts = members.stream()
                .filter(r -> r != null && r.getElement() != null)
                .collect(Collectors.groupingBy(ResonatorInfo::getElement, Collectors.counting()));

        StringBuilder sb = new StringBuilder();
        for (var entry : elementCounts.entrySet()) {
            if (entry.getValue() >= 2) {
                sb.append("触发「").append(entry.getKey().getDisplayName())
                  .append("」属性共鸣（").append(entry.getValue()).append("人）；");
            }
        }

        if (sb.isEmpty()) {
            return "未触发属性共鸣（建议搭配2名同属性角色触发共鸣加成）";
        }
        return sb.toString();
    }

    private String analyzeWeaponResonance(List<ResonatorInfo> members) {
        if (members == null || members.size() < 2) return "队伍人数不足";

        var weaponCounts = members.stream()
                .filter(r -> r != null && r.getWeaponType() != null)
                .collect(Collectors.groupingBy(ResonatorInfo::getWeaponType, Collectors.counting()));

        StringBuilder sb = new StringBuilder();
        for (var entry : weaponCounts.entrySet()) {
            if (entry.getValue() >= 2) {
                sb.append("触发「").append(entry.getKey().getDisplayName())
                  .append("」武器共鸣（").append(entry.getValue()).append("人）；");
            }
        }

        if (sb.isEmpty()) {
            return "未触发武器共鸣（建议搭配2名同武器类型角色）";
        }
        return sb.toString();
    }
}
