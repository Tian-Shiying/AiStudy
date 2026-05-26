package com.example.demo.service.yanyun;

import com.example.demo.model.yanyun.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 装备对比与评分服务
 */
@Service
@RequiredArgsConstructor
public class YanyunCompareService {

    private final YanyunDatabaseService databaseService;

    /**
     * 对比两件装备
     */
    public Optional<EquipmentComparison> compareEquipment(String leftName, String rightName) {
        Optional<YanyunEquipment> leftOpt = databaseService.getEquipment(leftName);
        Optional<YanyunEquipment> rightOpt = databaseService.getEquipment(rightName);

        if (leftOpt.isEmpty() || rightOpt.isEmpty()) {
            return Optional.empty();
        }

        YanyunEquipment left = leftOpt.get();
        YanyunEquipment right = rightOpt.get();

        int leftScore = calculateScore(left);
        int rightScore = calculateScore(right);
        int scoreDiff = leftScore - rightScore;

        // 基础属性对比
        Map<String, int[]> baseStatComparison = new LinkedHashMap<>();
        Set<String> allBaseKeys = new LinkedHashSet<>();
        if (left.getBaseStats() != null) allBaseKeys.addAll(left.getBaseStats().keySet());
        if (right.getBaseStats() != null) allBaseKeys.addAll(right.getBaseStats().keySet());

        for (String key : allBaseKeys) {
            int lv = left.getBaseStats() != null ? left.getBaseStats().getOrDefault(key, 0) : 0;
            int rv = right.getBaseStats() != null ? right.getBaseStats().getOrDefault(key, 0) : 0;
            baseStatComparison.put(key, new int[]{lv, rv, lv - rv});
        }

        // 独有属性
        List<String> leftOnlyStats = new ArrayList<>();
        List<String> rightOnlyStats = new ArrayList<>();
        if (left.getBonusStats() != null && right.getBonusStats() != null) {
            Set<String> leftBonus = left.getBonusStats().keySet();
            Set<String> rightBonus = right.getBonusStats().keySet();
            for (String k : leftBonus) {
                if (!rightBonus.contains(k)) leftOnlyStats.add(k + ":" + left.getBonusStats().get(k));
            }
            for (String k : rightBonus) {
                if (!leftBonus.contains(k)) rightOnlyStats.add(k + ":" + right.getBonusStats().get(k));
            }
        }

        // 结论
        String verdict = generateVerdict(left, right, leftScore, rightScore, scoreDiff);
        List<String> advantages = generateAdvantages(left, right, baseStatComparison);

        return Optional.of(EquipmentComparison.builder()
                .left(left)
                .right(right)
                .leftScore(leftScore)
                .rightScore(rightScore)
                .scoreDiff(scoreDiff)
                .baseStatComparison(baseStatComparison)
                .leftOnlyStats(leftOnlyStats)
                .rightOnlyStats(rightOnlyStats)
                .verdict(verdict)
                .advantages(advantages)
                .build());
    }

    /**
     * 计算装备综合评分
     */
    public int calculateScore(YanyunEquipment equip) {
        int score = 0;

        // 基础属性值之和
        if (equip.getBaseStats() != null) {
            for (int v : equip.getBaseStats().values()) {
                score += v;
            }
        }

        // 品质加分
        score += rarityBonus(equip.getRarity());

        // 套装加分
        if (equip.getSetName() != null && !equip.getSetName().isBlank()) {
            score += 50;
        }

        // 附加词条加分
        if (equip.getBonusStats() != null) {
            score += equip.getBonusStats().size() * 15;
        }

        // 等级要求折算（高等级装备基础属性已体现，这里不做额外加分）
        return score;
    }

    /**
     * 计算一套装备的总评分
     */
    public int calculateBuildScore(List<YanyunEquipment> equips) {
        if (equips == null || equips.isEmpty()) return 0;
        return equips.stream().mapToInt(this::calculateScore).sum();
    }

    /**
     * 获取所有装备名称列表（用于下拉选择）
     */
    public List<String> listEquipmentNames() {
        return databaseService.listAllEquipments().stream()
                .map(YanyunEquipment::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    // ========== 内部工具方法 ==========

    private int rarityBonus(String rarity) {
        return switch (rarity != null ? rarity : "") {
            case "金色" -> 150;
            case "紫色" -> 80;
            case "蓝色" -> 40;
            case "绿色" -> 20;
            case "白色" -> 10;
            default -> 0;
        };
    }

    private String generateVerdict(YanyunEquipment left, YanyunEquipment right,
                                    int leftScore, int rightScore, int diff) {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(left.getName()).append("】");
        if (diff > 30) {
            sb.append("明显优于");
        } else if (diff > 0) {
            sb.append("略优于");
        } else if (diff == 0) {
            sb.append("与");
        } else if (diff > -30) {
            sb.append("略逊于");
        } else {
            sb.append("明显逊于");
        }
        sb.append("【").append(right.getName()).append("】");
        sb.append("（评分 ").append(leftScore).append(" vs ").append(rightScore).append("）");
        return sb.toString();
    }

    private List<String> generateAdvantages(YanyunEquipment left, YanyunEquipment right,
                                             Map<String, int[]> baseStatComp) {
        List<String> adv = new ArrayList<>();

        // 品质优势
        int rarityDiff = rarityBonus(left.getRarity()) - rarityBonus(right.getRarity());
        if (rarityDiff > 0) adv.add("品质更高：" + left.getRarity() + " vs " + right.getRarity());
        if (rarityDiff < 0) adv.add("品质较低：" + left.getRarity() + " vs " + right.getRarity());

        // 基础属性优势
        for (Map.Entry<String, int[]> e : baseStatComp.entrySet()) {
            int d = e.getValue()[2];
            if (d > 0) adv.add(e.getKey() + " +" + d);
            else if (d < 0) adv.add(e.getKey() + " " + d);
        }

        // 套装优势
        boolean leftHasSet = left.getSetName() != null && !left.getSetName().isBlank();
        boolean rightHasSet = right.getSetName() != null && !right.getSetName().isBlank();
        if (leftHasSet && !rightHasSet) adv.add("拥有套装加成（" + left.getSetName() + "）");
        if (!leftHasSet && rightHasSet) adv.add("无套装加成（对方为" + right.getSetName() + "）");

        return adv;
    }
}
