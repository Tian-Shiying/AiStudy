package com.example.demo.service.azurlane;

import com.example.demo.model.wiki.ShipInfo;
import com.example.demo.model.wiki.ShipRarity;
import com.example.demo.service.wiki.ShipDatabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 碧蓝航线规划服务
 * 提供科研船推荐、建造推荐等长期规划建议
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AzurLanePlanningService {

    private final ShipDatabaseService shipDb;

    /**
     * 推荐当前值得追赶的科研船
     *
     * @param limit 返回数量上限
     * @return 科研船推荐列表
     */
    public List<ResearchRecommend> recommendResearch(int limit) {
        List<ShipInfo> researchShips = shipDb.listAll().stream()
                .filter(ShipInfo::isResearch)
                .sorted((a, b) -> Integer.compare(b.getRarity().getTier(), a.getRarity().getTier()))
                .collect(Collectors.toList());

        List<ResearchRecommend> result = new ArrayList<>();
        for (ShipInfo ship : researchShips) {
            String reason = buildResearchReason(ship);
            String timeEstimate = estimateResearchTime(ship.getRarity());
            result.add(new ResearchRecommend(ship.getName(), ship.getType().getDisplayName(),
                    ship.getRarity().getDisplayName(), ship.getRole(), reason, timeEstimate));
        }
        return result.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 根据建造池推荐目标舰船
     *
     * @param pool 建造池类型：heavy（重型）/light（轻型）/special（特型）/all（全部）
     * @param limit 返回数量上限
     * @return 建造推荐列表
     */
    public List<BuildRecommend> recommendBuild(String pool, int limit) {
        List<ShipInfo> buildableShips = shipDb.listAll().stream()
                .filter(s -> s.getObtainMethod() != null && s.getObtainMethod().contains("建造"))
                .collect(Collectors.toList());

        if (!"all".equalsIgnoreCase(pool)) {
            buildableShips = buildableShips.stream()
                    .filter(s -> matchBuildPool(s, pool))
                    .collect(Collectors.toList());
        }

        // 按稀有度和强度定位排序
        buildableShips.sort((a, b) -> {
            int rarityCompare = Integer.compare(b.getRarity().getTier(), a.getRarity().getTier());
            if (rarityCompare != 0) return rarityCompare;
            return Integer.compare(scoreRole(b.getRole()), scoreRole(a.getRole()));
        });

        List<BuildRecommend> result = new ArrayList<>();
        for (ShipInfo ship : buildableShips) {
            String reason = buildBuildReason(ship);
            result.add(new BuildRecommend(ship.getName(), ship.getType().getDisplayName(),
                    ship.getRarity().getDisplayName(), ship.getRole(), detectBuildPool(ship), reason));
        }
        return result.stream().limit(limit).collect(Collectors.toList());
    }

    private boolean matchBuildPool(ShipInfo ship, String pool) {
        String type = ship.getType().name();
        return switch (pool.toLowerCase()) {
            case "heavy" -> type.contains("BATTLESHIP") || type.contains("BATTLE_CRUISER")
                    || type.contains("AIRCRAFT_CARRIER") || type.contains("SUPER_CRUISER");
            case "light" -> type.contains("DESTROYER") || type.contains("LIGHT_CRUISER");
            case "special" -> type.contains("AIRCRAFT_CARRIER") || type.contains("LIGHT_CARRIER")
                    || type.contains("SUBMARINE");
            default -> true;
        };
    }

    private String detectBuildPool(ShipInfo ship) {
        String type = ship.getType().name();
        if (type.contains("DESTROYER") || type.contains("LIGHT_CRUISER")) {
            return "轻型建造";
        }
        if (type.contains("AIRCRAFT_CARRIER") || type.contains("LIGHT_CARRIER") || type.contains("SUBMARINE")) {
            return "特型建造";
        }
        return "重型建造";
    }

    private String buildResearchReason(ShipInfo ship) {
        String role = ship.getRole() != null ? ship.getRole() : "";
        if (role.contains("最强") || role.contains("顶级")) {
            return ship.getName() + "是" + role + "，在对应舰种中处于第一梯队，值得优先投入科研资源追赶。";
        }
        if (role.contains("承伤")) {
            return ship.getName() + "是优秀的承伤前排，能显著提升舰队生存能力，适合缺少前排坦度的玩家。";
        }
        if (role.contains("辅助")) {
            return ship.getName() + "提供强力辅助效果，在高压副本中能极大提升队伍上限。";
        }
        return ship.getName() + "定位" + role + "，可作为对应舰种的有力补充，根据box缺口选择。";
    }

    private String estimateResearchTime(ShipRarity rarity) {
        return switch (rarity) {
            case ULTRA_RARE -> "约 2-3 个月（彩船科研周期较长）";
            case SUPER_RARE -> "约 1-2 个月";
            default -> "约 2-4 周";
        };
    }

    private String buildBuildReason(ShipInfo ship) {
        String role = ship.getRole() != null ? ship.getRole() : "";
        if (role.contains("最强") || role.contains("顶级")) {
            return "当前版本高强度舰船，" + role + "，建造优先级极高。";
        }
        if (role.contains("承伤")) {
            return "优秀前排承伤，推图和BOSS战都有稳定发挥。";
        }
        if (role.contains("奶航") || role.contains("维修")) {
            return "强力治疗/辅助，能显著提升队伍续航。";
        }
        if (ship.isRetrofittable()) {
            return ship.getName() + "可改造，性价比极高，是萌新和缺船玩家的好选择。";
        }
        return "定位" + role + "，可作为对应舰种补充。";
    }

    private int scoreRole(String role) {
        if (role == null) return 0;
        if (role.contains("最强") || role.contains("顶级")) return 10;
        if (role.contains("承伤") || role.contains("奶航") || role.contains("最强辅助")) return 8;
        if (role.contains("输出") || role.contains("辅助")) return 6;
        return 3;
    }

    /**
     * 科研船推荐项
     */
    public record ResearchRecommend(String name, String type, String rarity,
                                     String role, String reason, String timeEstimate) {
    }

    /**
     * 建造推荐项
     */
    public record BuildRecommend(String name, String type, String rarity,
                                  String role, String pool, String reason) {
    }
}
