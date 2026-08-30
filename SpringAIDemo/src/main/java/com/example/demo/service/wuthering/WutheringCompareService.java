package com.example.demo.service.wuthering;

import com.example.demo.model.common.ComparisonResult;
import com.example.demo.model.wuthering.EchoSetInfo;
import com.example.demo.model.wuthering.ResonatorInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 鸣潮对比服务
 * 提供角色对比、声骸/武器对比能力
 */
@Service
@RequiredArgsConstructor
public class WutheringCompareService {

    private final ResonatorDatabaseService resonatorDb;
    private final EchoDatabaseService echoDb;

    /**
     * 对比两个共鸣者（角色）
     */
    public ComparisonResult compareResonators(String leftName, String rightName) {
        Optional<ResonatorInfo> leftOpt = resonatorDb.findByName(leftName);
        Optional<ResonatorInfo> rightOpt = resonatorDb.findByName(rightName);

        if (leftOpt.isEmpty() || rightOpt.isEmpty()) {
            return null;
        }

        ResonatorInfo left = leftOpt.get();
        ResonatorInfo right = rightOpt.get();

        List<String> leftAdvantages = new ArrayList<>();
        List<String> rightAdvantages = new ArrayList<>();
        Map<String, String> dimensionVerdicts = new LinkedHashMap<>();

        // 星级对比
        if (left.getRarity() > right.getRarity()) {
            dimensionVerdicts.put("rarity", left.getName() + " 星级更高（" + left.getRarity() + "星 vs " + right.getRarity() + "星）");
            leftAdvantages.add("星级更高");
        } else if (left.getRarity() < right.getRarity()) {
            dimensionVerdicts.put("rarity", right.getName() + " 星级更高（" + right.getRarity() + "星 vs " + left.getRarity() + "星）");
            rightAdvantages.add("星级更高");
        } else {
            dimensionVerdicts.put("rarity", "两角色星级相同（" + left.getRarity() + "星）");
        }

        // 属性对比
        if (left.getElement() == right.getElement()) {
            dimensionVerdicts.put("element", "两角色属性相同（" + displayName(left.getElement()) + "）");
        } else {
            dimensionVerdicts.put("element", left.getName() + "：" + displayName(left.getElement())
                    + "；" + right.getName() + "：" + displayName(right.getElement()));
        }

        // 武器类型对比
        if (left.getWeaponType() == right.getWeaponType()) {
            dimensionVerdicts.put("weaponType", "两角色武器类型相同（" + displayName(left.getWeaponType()) + "）");
        } else {
            dimensionVerdicts.put("weaponType", left.getName() + "：" + displayName(left.getWeaponType())
                    + "；" + right.getName() + "：" + displayName(right.getWeaponType()));
        }

        // 定位对比
        if (left.getRole() == right.getRole()) {
            dimensionVerdicts.put("role", "两角色定位相同（" + displayName(left.getRole()) + "）");
        } else {
            dimensionVerdicts.put("role", left.getName() + "：" + displayName(left.getRole())
                    + "；" + right.getName() + "：" + displayName(right.getRole()));
        }

        // 限定对比
        if (left.isLimited() && !right.isLimited()) {
            leftAdvantages.add("限定角色，通常强度更高");
        } else if (!left.isLimited() && right.isLimited()) {
            rightAdvantages.add("限定角色，通常强度更高");
        }

        // 综合结论
        StringBuilder verdict = new StringBuilder();
        if (left.getRarity() > right.getRarity()) {
            verdict.append(left.getName()).append("在星级上更有优势，适合作为队伍核心培养。");
        } else if (left.getRarity() < right.getRarity()) {
            verdict.append(right.getName()).append("在星级上更有优势，适合作为队伍核心培养。");
        } else {
            verdict.append("两角色星级相近，");
            if (left.isLimited() && !right.isLimited()) {
                verdict.append("建议优先获取限定角色 ").append(left.getName()).append("。");
            } else if (!left.isLimited() && right.isLimited()) {
                verdict.append("建议优先获取限定角色 ").append(right.getName()).append("。");
            } else {
                verdict.append("可根据队伍属性和定位需求选择。");
            }
        }

        return ComparisonResult.builder()
                .left(left)
                .right(right)
                .verdict(verdict.toString())
                .leftAdvantages(leftAdvantages)
                .rightAdvantages(rightAdvantages)
                .dimensionVerdicts(dimensionVerdicts)
                .build();
    }

    /**
     * 对比两个声骸/武器
     */
    public ComparisonResult compareEchoes(String leftName, String rightName) {
        Optional<EchoSetInfo> leftOpt = echoDb.findByName(leftName);
        Optional<EchoSetInfo> rightOpt = echoDb.findByName(rightName);

        if (leftOpt.isEmpty() || rightOpt.isEmpty()) {
            return null;
        }

        EchoSetInfo left = leftOpt.get();
        EchoSetInfo right = rightOpt.get();

        List<String> leftAdvantages = new ArrayList<>();
        List<String> rightAdvantages = new ArrayList<>();
        Map<String, String> dimensionVerdicts = new LinkedHashMap<>();

        // 类型对比
        if (left.getType() == right.getType()) {
            dimensionVerdicts.put("type", "两件类型相同（" + displayName(left.getType()) + "）");
        } else {
            dimensionVerdicts.put("type", left.getName() + "：" + displayName(left.getType())
                    + "；" + right.getName() + "：" + displayName(right.getType()));
        }

        // 适用属性对比
        if (left.getElement() == right.getElement()) {
            dimensionVerdicts.put("element", "适用属性相同（" + displayName(left.getElement()) + "）");
        } else {
            dimensionVerdicts.put("element", left.getName() + "：" + displayName(left.getElement())
                    + "；" + right.getName() + "：" + displayName(right.getElement()));
        }

        // 评级对比
        int leftTier = tierValue(left.getTier());
        int rightTier = tierValue(right.getTier());
        if (leftTier > rightTier) {
            dimensionVerdicts.put("tier", left.getName() + " 评级更高（" + left.getTier() + " vs " + right.getTier() + "）");
            leftAdvantages.add("评级更高");
        } else if (leftTier < rightTier) {
            dimensionVerdicts.put("tier", right.getName() + " 评级更高（" + right.getTier() + " vs " + left.getTier() + "）");
            rightAdvantages.add("评级更高");
        } else {
            dimensionVerdicts.put("tier", "两件评级相同（" + left.getTier() + "）");
        }

        // 综合结论
        StringBuilder verdict = new StringBuilder();
        if (leftTier > rightTier) {
            verdict.append(left.getName()).append("在综合评级上更有优势，推荐优先获取。");
        } else if (leftTier < rightTier) {
            verdict.append(right.getName()).append("在综合评级上更有优势，推荐优先获取。");
        } else {
            verdict.append("两件评级相近，可根据适用属性和角色定位选择。");
        }

        return ComparisonResult.builder()
                .left(left)
                .right(right)
                .verdict(verdict.toString())
                .leftAdvantages(leftAdvantages)
                .rightAdvantages(rightAdvantages)
                .dimensionVerdicts(dimensionVerdicts)
                .build();
    }

    /**
     * 获取所有角色名称列表
     */
    public List<String> listResonatorNames() {
        return resonatorDb.listAll().stream()
                .map(ResonatorInfo::getName)
                .sorted()
                .toList();
    }

    /**
     * 获取所有声骸/武器名称列表
     */
    public List<String> listEchoNames() {
        return echoDb.listAll().stream()
                .map(EchoSetInfo::getName)
                .sorted()
                .toList();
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

    /**
     * 安全获取枚举显示名称
     */
    private String displayName(Object enumValue) {
        if (enumValue == null) {
            return "未知";
        }
        try {
            return (String) enumValue.getClass().getMethod("getDisplayName").invoke(enumValue);
        } catch (Exception e) {
            return enumValue.toString();
        }
    }
}
