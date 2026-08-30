package com.example.demo.service.azurlane;

import com.example.demo.model.wiki.EquipmentComparison;
import com.example.demo.model.wiki.EquipmentInfo;
import com.example.demo.service.wiki.EquipmentDatabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 装备对比器服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentCompareService {

    private final EquipmentDatabaseService equipmentDb;

    public EquipmentComparison compare(String leftName, String rightName) {
        Optional<EquipmentInfo> leftOpt = equipmentDb.findByName(leftName);
        Optional<EquipmentInfo> rightOpt = equipmentDb.findByName(rightName);

        if (leftOpt.isEmpty() || rightOpt.isEmpty()) {
            return null;
        }

        EquipmentInfo left = leftOpt.get();
        EquipmentInfo right = rightOpt.get();

        List<String> leftAdvantages = new ArrayList<>();
        List<String> rightAdvantages = new ArrayList<>();

        // 类型对比
        String typeVerdict;
        if (left.getType() == right.getType()) {
            typeVerdict = "两件装备类型相同（" + left.getType().getDisplayName() + "）";
        } else {
            typeVerdict = left.getName() + " 为 " + left.getType().getDisplayName()
                    + "，" + right.getName() + " 为 " + right.getType().getDisplayName();
        }

        // 属性对比
        String statsVerdict;
        if (left.getMainStats().equals(right.getMainStats())) {
            statsVerdict = "两件装备主属性相同";
        } else {
            statsVerdict = left.getName() + "：" + left.getMainStats()
                    + "；" + right.getName() + "：" + right.getMainStats();
        }

        // 适用舰种对比
        String applicableVerdict;
        List<String> leftApplicable = left.getApplicableShipTypes() != null ? left.getApplicableShipTypes() : List.of();
        List<String> rightApplicable = right.getApplicableShipTypes() != null ? right.getApplicableShipTypes() : List.of();
        if (leftApplicable.containsAll(rightApplicable) && rightApplicable.containsAll(leftApplicable)) {
            applicableVerdict = "适用舰种相同（" + String.join("、", leftApplicable) + "）";
        } else {
            applicableVerdict = left.getName() + "：" + String.join("、", leftApplicable)
                    + "；" + right.getName() + "：" + String.join("、", rightApplicable);
        }

        // 获取方式对比
        String obtainVerdict;
        boolean leftEasier = isEasyObtain(left.getObtainMethod());
        boolean rightEasier = isEasyObtain(right.getObtainMethod());
        if (leftEasier && !rightEasier) {
            obtainVerdict = left.getName() + "更容易获取（" + left.getObtainMethod() + "）";
            leftAdvantages.add("获取途径更平民");
        } else if (!leftEasier && rightEasier) {
            obtainVerdict = right.getName() + "更容易获取（" + right.getObtainMethod() + "）";
            rightAdvantages.add("获取途径更平民");
        } else {
            obtainVerdict = left.getName() + "：" + left.getObtainMethod()
                    + "；" + right.getName() + "：" + right.getObtainMethod();
        }

        // 等级对比
        String tierVerdict;
        int leftTier = tierValue(left.getTier());
        int rightTier = tierValue(right.getTier());
        if (leftTier > rightTier) {
            tierVerdict = left.getName() + "评级更高（" + left.getTier() + " vs " + right.getTier() + "）";
            leftAdvantages.add("装备评级更高");
        } else if (leftTier < rightTier) {
            tierVerdict = right.getName() + "评级更高（" + right.getTier() + " vs " + left.getTier() + "）";
            rightAdvantages.add("装备评级更高");
        } else {
            tierVerdict = "两件装备评级相同（" + left.getTier() + "）";
        }

        // 综合结论
        StringBuilder verdict = new StringBuilder();
        if (leftTier > rightTier) {
            verdict.append(left.getName()).append("在综合评级上更有优势，推荐优先获取。");
        } else if (leftTier < rightTier) {
            verdict.append(right.getName()).append("在综合评级上更有优势，推荐优先获取。");
        } else {
            verdict.append("两件装备评级相近，");
            if (leftEasier && !rightEasier) {
                verdict.append("建议优先获取更容易入手的 ").append(left.getName()).append("。");
            } else if (!leftEasier && rightEasier) {
                verdict.append("建议优先获取更容易入手的 ").append(right.getName()).append("。");
            } else {
                verdict.append("可根据实际box和装备缺口选择。");
            }
        }

        return EquipmentComparison.builder()
                .left(left)
                .right(right)
                .typeVerdict(typeVerdict)
                .statsVerdict(statsVerdict)
                .applicableVerdict(applicableVerdict)
                .obtainVerdict(obtainVerdict)
                .tierVerdict(tierVerdict)
                .verdict(verdict.toString())
                .leftAdvantages(leftAdvantages)
                .rightAdvantages(rightAdvantages)
                .build();
    }

    private boolean isEasyObtain(String obtainMethod) {
        if (obtainMethod == null) return false;
        String m = obtainMethod;
        return m.contains("科技箱") || m.contains("主线") || m.contains("建造");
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
}
