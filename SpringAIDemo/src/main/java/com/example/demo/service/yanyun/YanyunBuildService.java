package com.example.demo.service.yanyun;

import com.example.demo.model.yanyun.*;
import com.example.demo.service.common.SceneBasedRecommendationEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Build 搭配推荐服务
 * 根据玩家偏好推荐武学+心法+装备的最优搭配
 */
@Service
@RequiredArgsConstructor
public class YanyunBuildService implements SceneBasedRecommendationEngine<YanyunBuildRequest, BuildRecommendation> {

    private final YanyunDatabaseService databaseService;

    /**
     * 智能推荐 Build
     */
    @Override
    public BuildRecommendation recommend(YanyunBuildRequest request) {
        String weaponType = request != null ? request.getWeaponType() : null;
        String faction = request != null ? request.getFaction() : null;
        // 默认场景
        String targetScene = (request == null || request.getScene() == null || request.getScene().isBlank()) ? "通用" : request.getScene();

        // 1. 选择核心武学
        List<MartialArt> candidates = databaseService.listAllMartialArts();
        if (weaponType != null && !weaponType.isBlank()) {
            candidates = candidates.stream()
                    .filter(a -> a.getWeaponType() != null && a.getWeaponType().contains(weaponType))
                    .collect(Collectors.toList());
        }
        if (faction != null && !faction.isBlank()) {
            candidates = candidates.stream()
                    .filter(a -> a.getFaction() != null && a.getFaction().contains(faction))
                    .collect(Collectors.toList());
        }
        // 按场景匹配排序
        candidates.sort((a, b) -> {
            int sa = sceneMatchScore(a.getSuitFor(), targetScene);
            int sb = sceneMatchScore(b.getSuitFor(), targetScene);
            return sb - sa;
        });

        if (candidates.isEmpty()) {
            return null;
        }

        MartialArt coreArt = candidates.get(0);
        String coreFaction = coreArt.getFaction();
        String coreWeapon = coreArt.getWeaponType();

        // 2. 选择心法（2-3个）
        List<HeartMethod> heartCandidates = databaseService.listAllHeartMethods();
        List<HeartMethod> selectedHearts = new ArrayList<>();

        // 优先选推荐搭配的心法
        if (coreArt.getSuitFor() != null && coreArt.getSuitFor().contains("PVP")) {
            selectedHearts.addAll(pickHeartByType(heartCandidates, "进攻", 1));
            selectedHearts.addAll(pickHeartByType(heartCandidates, "通用", 1));
        } else if (coreArt.getSuitFor() != null && coreArt.getSuitFor().contains("PVE")) {
            selectedHearts.addAll(pickHeartByType(heartCandidates, "进攻", 1));
            selectedHearts.addAll(pickHeartByType(heartCandidates, "防御", 1));
        } else {
            selectedHearts.addAll(pickHeartByType(heartCandidates, "通用", 1));
            selectedHearts.addAll(pickHeartByType(heartCandidates, "进攻", 1));
        }

        // 去重
        selectedHearts = selectedHearts.stream()
                .distinct()
                .limit(3)
                .collect(Collectors.toList());

        // 3. 选择装备（4-6件，优先套装）
        List<YanyunEquipment> equipCandidates = databaseService.listAllEquipments();
        List<YanyunEquipment> selectedEquips = new ArrayList<>();

        // 先尝试匹配流派
        if (coreFaction != null && !coreFaction.isBlank()) {
            selectedEquips = equipCandidates.stream()
                    .filter(e -> e.getSuitFaction() != null && e.getSuitFaction().contains(coreFaction))
                    .limit(6)
                    .collect(Collectors.toList());
        }
        // 不够则补充通用装备
        final List<YanyunEquipment> matchedEquips = selectedEquips;
        if (matchedEquips.size() < 4) {
            final int need = 6 - matchedEquips.size();
            List<YanyunEquipment> general = equipCandidates.stream()
                    .filter(e -> !matchedEquips.contains(e))
                    .filter(e -> "通用".equals(e.getSuitFaction()) || e.getSuitFaction() == null || e.getSuitFaction().isBlank())
                    .limit(need)
                    .collect(Collectors.toList());
            matchedEquips.addAll(general);
        }

        // 4. 组装推荐
        String buildName = coreArt.getName() + " · " + targetScene + "流派";
        String description = generateDescription(coreArt, selectedHearts, selectedEquips);
        String strategy = generateStrategy(coreArt, selectedHearts, targetScene);
        List<String> statPriority = generateStatPriority(coreArt, targetScene);

        // 计算综合评分
        double overallScore = calculateOverallScore(coreArt, selectedHearts, selectedEquips, targetScene);

        return BuildRecommendation.builder()
                .name(buildName)
                .scene(targetScene)
                .coreMartialArt(coreArt)
                .heartMethods(selectedHearts)
                .equipments(selectedEquips)
                .description(description)
                .strategy(strategy)
                .difficulty(coreArt.getDifficulty())
                .statPriority(statPriority)
                .overallScore(overallScore)
                .build();
    }

    @Override
    public List<String> getSupportedScenes() {
        return List.of("通用", "PVE", "PVP");
    }

    /**
     * 随机推荐一个 Build（用于首页展示）
     */
    public List<BuildRecommendation> listPresetBuilds() {
        List<BuildRecommendation> builds = new ArrayList<>();

        // 预设几个经典搭配
        String[][] presets = {
                {"枪", "天泉", "PVE"},
                {"剑", "孤云", "PVP"},
                {"双刀", "醉花阴", "PVP"},
                {"伞", "醉花阴", "PVE"},
                {"陌刀", "天泉", "PVE"},
        };

        for (String[] p : presets) {
            BuildRecommendation build = recommend(YanyunBuildRequest.builder()
                    .weaponType(p[0]).faction(p[1]).scene(p[2]).build());
            if (build != null) {
                builds.add(build);
            }
        }

        return builds;
    }

    // ========== 内部工具方法 ==========

    private int sceneMatchScore(String suitFor, String targetScene) {
        if (suitFor == null) return 0;
        if (suitFor.contains(targetScene)) return 10;
        if (suitFor.contains("通用")) return 5;
        return 0;
    }

    private List<HeartMethod> pickHeartByType(List<HeartMethod> all, String type, int limit) {
        return all.stream()
                .filter(h -> h.getType() != null && h.getType().contains(type))
                .filter(h -> !"普通".equals(h.getRarity()))
                .sorted((a, b) -> rarityScore(b.getRarity()) - rarityScore(a.getRarity()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private int rarityScore(String rarity) {
        return switch (rarity != null ? rarity : "") {
            case "珍贵" -> 3;
            case "稀有" -> 2;
            case "普通" -> 1;
            default -> 0;
        };
    }

    private int equipRarityScore(String rarity) {
        return switch (rarity != null ? rarity : "") {
            case "金色" -> 5;
            case "紫色" -> 4;
            case "蓝色" -> 3;
            case "绿色" -> 2;
            case "白色" -> 1;
            default -> 0;
        };
    }

    private String generateDescription(MartialArt art, List<HeartMethod> hearts, List<YanyunEquipment> equips) {
        StringBuilder sb = new StringBuilder();
        sb.append("以【").append(art.getName()).append("】为核心输出手段，");
        sb.append("搭配");
        for (int i = 0; i < hearts.size(); i++) {
            sb.append("【").append(hearts.get(i).getName()).append("】");
            if (i < hearts.size() - 1) sb.append("和");
        }
        sb.append("提供");
        boolean hasOffense = hearts.stream().anyMatch(h -> "进攻".equals(h.getType()));
        boolean hasDefense = hearts.stream().anyMatch(h -> "防御".equals(h.getType()));
        if (hasOffense && hasDefense) sb.append("攻守兼备的");
        else if (hasOffense) sb.append("极限输出的");
        else sb.append("稳健生存的");
        sb.append("属性支撑。");

        Set<String> setNames = equips.stream()
                .map(YanyunEquipment::getSetName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (!setNames.isEmpty()) {
            sb.append("装备选用");
            sb.append(String.join("、", setNames));
            sb.append("套装，激活完整套装效果。");
        }
        return sb.toString();
    }

    private String generateStrategy(MartialArt art, List<HeartMethod> hearts, String scene) {
        StringBuilder sb = new StringBuilder();
        if (art.getMoves() != null && !art.getMoves().isEmpty()) {
            sb.append("核心输出循环：以【").append(art.getMoves().get(0)).append("】起手，");
            if (art.getMoves().size() > 1) {
                sb.append("接【").append(art.getMoves().get(1)).append("】打满伤害。");
            }
        }
        boolean hasDefense = hearts.stream().anyMatch(h -> "防御".equals(h.getType()) || "辅助".equals(h.getType()));
        if (hasDefense) {
            sb.append("注意保持防御心法效果，低血量时优先走位回复。");
        }
        if ("PVP".equals(scene)) {
            sb.append("PVP中注意控制技能释放时机，优先击杀对方治疗或输出核心。");
        } else if ("PVE".equals(scene)) {
            sb.append("PVE中注意Boss技能预警，及时翻滚躲避红圈范围攻击。");
        }
        return sb.toString();
    }

    private double calculateOverallScore(MartialArt art, List<HeartMethod> hearts, List<YanyunEquipment> equips, String scene) {
        double score = 60; // 基础分

        // 武学场景匹配加分
        if (art.getSuitFor() != null && art.getSuitFor().contains(scene)) {
            score += 15;
        } else if (art.getSuitFor() != null && art.getSuitFor().contains("通用")) {
            score += 8;
        }

        // 心法稀有度加分
        for (HeartMethod h : hearts) {
            score += rarityScore(h.getRarity()) * 3;
        }

        // 装备品质加分
        for (YanyunEquipment e : equips) {
            score += equipRarityScore(e.getRarity()) * 1.5;
            if (e.getSetName() != null && !e.getSetName().isBlank()) {
                score += 3;
            }
        }

        // 难度惩罚
        if ("困难".equals(art.getDifficulty())) {
            score -= 5;
        }

        return Math.min(100, Math.round(score));
    }

    private List<String> generateStatPriority(MartialArt art, String scene) {
        List<String> stats = new ArrayList<>();
        if (art.getWeaponType() != null && (art.getWeaponType().contains("剑") || art.getWeaponType().contains("枪") || art.getWeaponType().contains("双刀"))) {
            stats.add("会心/暴击率");
            stats.add("攻击力");
        } else if (art.getWeaponType() != null && art.getWeaponType().contains("陌刀")) {
            stats.add("破防");
            stats.add("攻击力");
        } else if (art.getWeaponType() != null && art.getWeaponType().contains("伞")) {
            stats.add("治疗效果");
            stats.add("内力上限");
        }
        if ("PVP".equals(scene)) {
            stats.add("气血上限");
            stats.add("防御力");
        }
        stats.add("装备掉率/蹊跷");
        return stats;
    }
}
