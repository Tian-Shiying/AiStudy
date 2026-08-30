package com.example.demo.service.wuthering;

import com.example.demo.model.wuthering.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 鸣潮声骸+武器推荐服务
 * 根据角色属性、定位和武器类型推荐适配装备
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EchoRecommendService {

    private final ResonatorDatabaseService resonatorDb;
    private final EchoDatabaseService echoDb;

    public EchoRecommendation recommend(String resonatorName) {
        Optional<ResonatorInfo> opt = resonatorDb.findByName(resonatorName);
        if (opt.isEmpty()) {
            return null;
        }

        ResonatorInfo target = opt.get();
        Element element = target.getElement();
        Role role = target.getRole();
        WeaponType weaponType = target.getWeaponType();

        // 声骸套装推荐
        List<EchoSetInfo> echoSets = recommendEchoSets(element, role);

        // 武器推荐
        List<EchoSetInfo> weapons = recommendWeapons(weaponType, role);

        // 构建策略说明
        String strategy = buildStrategy(target, element, role);
        String mainStatPriority = buildMainStatPriority(role);
        String subStatPriority = buildSubStatPriority(role);

        return EchoRecommendation.builder()
                .target(target)
                .echoSets(echoSets)
                .weapons(weapons)
                .echoStrategy(strategy)
                .mainStatPriority(mainStatPriority)
                .subStatPriority(subStatPriority)
                .build();
    }

    private List<EchoSetInfo> recommendEchoSets(Element element, Role role) {
        List<EchoSetInfo> allEchoes = echoDb.findSuitsFor(element, role);

        // 根据角色定位调整排序
        List<EchoSetInfo> result = new ArrayList<>(allEchoes);

        // 主C优先本属性伤害套装
        if (role == Role.MAIN_DPS || role == Role.SUB_DPS) {
            result.sort((a, b) -> {
                int sa = scoreEchoForDPS(a, element);
                int sb = scoreEchoForDPS(b, element);
                return Integer.compare(sb, sa);
            });
        } else if (role == Role.HEALER) {
            result.sort((a, b) -> {
                int sa = scoreEchoForHealer(a);
                int sb = scoreEchoForHealer(b);
                return Integer.compare(sb, sa);
            });
        } else if (role == Role.SUPPORT) {
            result.sort((a, b) -> {
                int sa = scoreEchoForSupport(a);
                int sb = scoreEchoForSupport(b);
                return Integer.compare(sb, sa);
            });
        }

        return result.stream().limit(5).collect(Collectors.toList());
    }

    private List<EchoSetInfo> recommendWeapons(WeaponType weaponType, Role role) {
        List<EchoSetInfo> allWeapons = echoDb.findWeaponsFor(weaponType);

        // 根据角色定位筛选更合适的武器
        allWeapons.sort((a, b) -> {
            int sa = scoreWeaponForRole(a, role);
            int sb = scoreWeaponForRole(b, role);
            if (sa != sb) return Integer.compare(sb, sa);
            // 同分数按 tier 排序
            return Integer.compare(tierValue(b.getTier()), tierValue(a.getTier()));
        });

        return allWeapons.stream().limit(5).collect(Collectors.toList());
    }

    private int scoreEchoForDPS(EchoSetInfo echo, Element element) {
        int score = tierValue(echo.getTier()) * 10;
        // 本属性套装加分
        if (echo.getElement() != null && echo.getElement() == element) {
            score += 20;
        }
        // 通用输出套（不绝余音/轻云出月）分数低一点
        if (echo.getElement() == null) {
            score += 5;
        }
        return score;
    }

    private int scoreEchoForHealer(EchoSetInfo echo) {
        int score = tierValue(echo.getTier()) * 10;
        String name = echo.getName();
        if (name.contains("隐世回音")) score += 30;
        if (name.contains("不绝余音")) score += 15;
        if (name.contains("轻云出月")) score += 10;
        return score;
    }

    private int scoreEchoForSupport(EchoSetInfo echo) {
        int score = tierValue(echo.getTier()) * 10;
        String name = echo.getName();
        if (name.contains("轻云出月")) score += 25;
        if (name.contains("不绝余音")) score += 20;
        if (name.contains("隐世回音")) score += 10;
        return score;
    }

    private int scoreWeaponForRole(EchoSetInfo weapon, Role role) {
        int score = 0;
        String stats = weapon.getMainStats();
        String bonus = weapon.getSetBonus();

        switch (role) {
            case MAIN_DPS, SUB_DPS -> {
                if (stats.contains("暴击") || stats.contains("爆伤")) score += 15;
                if (bonus.contains("伤害") || bonus.contains("攻击")) score += 10;
            }
            case HEALER -> {
                if (stats.contains("治疗") || stats.contains("共鸣效率")) score += 15;
                if (bonus.contains("治疗") || bonus.contains("回能")) score += 10;
            }
            case SUPPORT -> {
                if (stats.contains("共鸣效率") || stats.contains("攻击")) score += 15;
                if (bonus.contains("充能") || bonus.contains("增益")) score += 10;
            }
        }
        return score;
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

    private String buildStrategy(ResonatorInfo target, Element element, Role role) {
        StringBuilder sb = new StringBuilder();
        sb.append(target.getName()).append("（").append(element.getDisplayName())
          .append("/").append(target.getWeaponType().getDisplayName()).append("）的装备推荐思路：\n");

        switch (role) {
            case MAIN_DPS -> sb.append("主C角色优先选择对应属性的5件套声骸（如")
                    .append(element.getDisplayName()).append("属性选对应套装），" +
                    "4费声骸优先选择暴击率/暴击伤害，3费选属性伤害加成，1费选攻击%。" +
                    "武器优先选择暴击/爆伤副词条的5星武器。");
            case SUB_DPS -> sb.append("副C角色可选择对应属性套装或「轻云出月」辅助套，" +
                    "根据队伍需求调整。需要兼顾一定输出和辅助能力。" +
                    "武器选择攻击/暴击副词条即可。");
            case HEALER -> sb.append("治疗角色优先「隐世回音」套装，" +
                    "主词条选择治疗加成和攻击%。" +
                    "武器优先选择攻击副词条或共鸣效率的武器，保证治疗量和充能。");
            case SUPPORT -> sb.append("辅助角色优先「轻云出月」或「不绝余音」套装，" +
                    "主词条选择共鸣效率保证大招循环。" +
                    "武器选择充能/攻击副词条。");
        }

        return sb.toString();
    }

    private String buildMainStatPriority(Role role) {
        return switch (role) {
            case MAIN_DPS -> "4费：暴击率/暴击伤害 > 3费：属性伤害加成 ×2 > 1费：攻击% ×2";
            case SUB_DPS -> "4费：暴击率/暴击伤害 > 3费：属性伤害加成/攻击% > 1费：攻击%";
            case HEALER -> "4费：治疗加成/攻击% > 3费：攻击% ×2 > 1费：攻击% ×2";
            case SUPPORT -> "4费：共鸣效率/攻击% > 3费：共鸣效率/攻击% > 1费：攻击%";
            default -> "根据角色定位选择主词条";
        };
    }

    private String buildSubStatPriority(Role role) {
        return switch (role) {
            case MAIN_DPS, SUB_DPS -> "暴击率 = 暴击伤害 > 攻击% > 共鸣效率 > 普攻/重击/技能加成";
            case HEALER -> "攻击% > 共鸣效率 > 暴击率（输出型）/ 生命%（生存型）";
            case SUPPORT -> "共鸣效率 > 攻击% > 暴击率 > 暴击伤害";
            default -> "暴击率 > 暴击伤害 > 攻击% > 共鸣效率";
        };
    }
}
