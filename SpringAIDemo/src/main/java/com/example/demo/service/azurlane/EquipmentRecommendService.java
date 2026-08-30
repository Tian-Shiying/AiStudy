package com.example.demo.service.azurlane;

import com.example.demo.model.wiki.*;
import com.example.demo.service.wiki.EquipmentDatabaseService;
import com.example.demo.service.wiki.ShipDatabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 装备推荐服务
 * 根据舰船类型和定位推荐装备
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentRecommendService {

    private final ShipDatabaseService shipDb;
    private final EquipmentDatabaseService equipDb;

    public EquipmentRecommendation recommend(String shipName) {
        Optional<ShipInfo> shipOpt = shipDb.findByName(shipName);
        if (shipOpt.isEmpty()) {
            return null;
        }

        ShipInfo ship = shipOpt.get();
        ShipType type = ship.getType();
        String role = ship.getRole() != null ? ship.getRole() : "";

        List<EquipmentInfo> allEquips = equipDb.listAll();

        List<EquipmentInfo> mainGuns = new ArrayList<>();
        List<EquipmentInfo> secondaryWeapons = new ArrayList<>();
        List<EquipmentInfo> antiAirGuns = new ArrayList<>();
        List<EquipmentInfo> aircrafts = new ArrayList<>();
        List<EquipmentInfo> devices = new ArrayList<>();

        // 根据舰种匹配装备槽
        switch (type) {
            case DESTROYER -> {
                mainGuns = findEquips(allEquips, EquipmentType.MAIN_GUN_DD, "驱逐");
                secondaryWeapons = findEquips(allEquips, EquipmentType.TORPEDO, "驱逐");
                antiAirGuns = findEquips(allEquips, EquipmentType.ANTI_AIR, "全部");
                devices = getDevicesFor(role);
            }
            case LIGHT_CRUISER -> {
                mainGuns = findEquips(allEquips, EquipmentType.MAIN_GUN_CL, "轻巡");
                secondaryWeapons = findEquips(allEquips, EquipmentType.TORPEDO, "轻巡");
                antiAirGuns = findEquips(allEquips, EquipmentType.ANTI_AIR, "全部");
                devices = getDevicesFor(role);
            }
            case HEAVY_CRUISER, SUPER_CRUISER -> {
                mainGuns = findEquips(allEquips, EquipmentType.MAIN_GUN_CA, "重巡");
                secondaryWeapons = findEquips(allEquips, EquipmentType.TORPEDO, "重巡");
                antiAirGuns = findEquips(allEquips, EquipmentType.ANTI_AIR, "全部");
                devices = getDevicesFor(role);
            }
            case BATTLESHIP, BATTLE_CRUISER -> {
                mainGuns = findEquips(allEquips, EquipmentType.MAIN_GUN_BB, "战列");
                secondaryWeapons = new ArrayList<>(); // 战列无鱼雷槽
                antiAirGuns = findEquips(allEquips, EquipmentType.ANTI_AIR, "全部");
                devices = getDevicesFor(role);
            }
            case AIRCRAFT_CARRIER, LIGHT_CARRIER -> {
                // 航母主槽是战斗机+轰炸机+鱼雷机
                aircrafts = findAircrafts(allEquips);
                antiAirGuns = new ArrayList<>(); // 航母无防空炮
                devices = getDevicesFor(role);
            }
            case SUBMARINE, SUBMARINE_CARRIER -> {
                mainGuns = new ArrayList<>(); // 潜艇主武器是鱼雷
                secondaryWeapons = findEquips(allEquips, EquipmentType.TORPEDO, "驱逐");
                devices = getDevicesFor(role);
            }
            case REPAIR_SHIP -> {
                antiAirGuns = findEquips(allEquips, EquipmentType.ANTI_AIR, "全部");
                devices = getDevicesFor("辅助");
            }
            default -> {
                mainGuns = new ArrayList<>();
                secondaryWeapons = new ArrayList<>();
                antiAirGuns = new ArrayList<>();
                devices = getDevicesFor(role);
            }
        }

        // 按T0优先排序
        mainGuns.sort(this::sortByTier);
        secondaryWeapons.sort(this::sortByTier);
        antiAirGuns.sort(this::sortByTier);
        aircrafts.sort(this::sortByTier);
        devices.sort(this::sortByTier);

        // 截取前5个
        int limit = 5;
        mainGuns = mainGuns.stream().limit(limit).collect(Collectors.toList());
        secondaryWeapons = secondaryWeapons.stream().limit(limit).collect(Collectors.toList());
        antiAirGuns = antiAirGuns.stream().limit(limit).collect(Collectors.toList());
        aircrafts = aircrafts.stream().limit(limit).collect(Collectors.toList());
        devices = devices.stream().limit(limit).collect(Collectors.toList());

        return EquipmentRecommendation.builder()
                .targetShip(ship)
                .mainGuns(mainGuns)
                .secondaryWeapons(secondaryWeapons)
                .antiAirGuns(antiAirGuns)
                .aircrafts(aircrafts)
                .devices(devices)
                .strategy(buildStrategy(ship, type, role))
                .build();
    }

    private List<EquipmentInfo> findEquips(List<EquipmentInfo> all, EquipmentType type, String applicable) {
        return all.stream()
                .filter(e -> e.getType() == type)
                .filter(e -> e.getApplicableShipTypes() != null
                        && e.getApplicableShipTypes().stream().anyMatch(a -> a.contains(applicable) || applicable.equals("全部")))
                .sorted(this::sortByTier)
                .collect(Collectors.toList());
    }

    private List<EquipmentInfo> findAircrafts(List<EquipmentInfo> all) {
        return all.stream()
                .filter(e -> e.getType() == EquipmentType.FIGHTER
                        || e.getType() == EquipmentType.DIVE_BOMBER
                        || e.getType() == EquipmentType.TORPEDO_BOMBER)
                .sorted(this::sortByTier)
                .collect(Collectors.toList());
    }

    private List<EquipmentInfo> getDevicesFor(String role) {
        List<EquipmentInfo> all = equipDb.listAll();
        List<EquipmentInfo> devices = all.stream()
                .filter(e -> e.getType() == EquipmentType.DEVICE)
                .sorted(this::sortByTier)
                .collect(Collectors.toList());

        // 根据定位调整设备优先级
        if (role.contains("承伤") || role.contains("生存")) {
            // 承伤优先舵机、维修工具
            devices.sort((a, b) -> {
                int sa = scoreDeviceForTank(a);
                int sb = scoreDeviceForTank(b);
                return Integer.compare(sb, sa);
            });
        } else if (role.contains("输出") || role.contains("主力")) {
            // 输出优先装填、火控
            devices.sort((a, b) -> {
                int sa = scoreDeviceForDamage(a);
                int sb = scoreDeviceForDamage(b);
                return Integer.compare(sb, sa);
            });
        } else if (role.contains("航母") || role.contains("奶航")) {
            // 航母优先液压弹射
            devices.sort((a, b) -> {
                int sa = scoreDeviceForCarrier(a);
                int sb = scoreDeviceForCarrier(b);
                return Integer.compare(sb, sa);
            });
        }
        return devices;
    }

    private int scoreDeviceForTank(EquipmentInfo e) {
        String s = e.getMainStats();
        int score = 0;
        if (s.contains("机动")) score += 3;
        if (s.contains("耐久")) score += 2;
        if (s.contains("回血")) score += 3;
        if (s.contains("舵机")) score += 5;
        if (s.contains("维修")) score += 4;
        if (s.contains("珍珠")) score += 3;
        return score;
    }

    private int scoreDeviceForDamage(EquipmentInfo e) {
        String s = e.getMainStats();
        int score = 0;
        if (s.contains("装填")) score += 3;
        if (s.contains("命中")) score += 2;
        if (s.contains("火控")) score += 4;
        if (s.contains("弹链")) score += 4;
        return score;
    }

    private int scoreDeviceForCarrier(EquipmentInfo e) {
        String s = e.getMainStats();
        int score = 0;
        if (s.contains("航空")) score += 5;
        if (s.contains("液压")) score += 5;
        if (s.contains("副油箱")) score += 3;
        return score;
    }

    private int sortByTier(EquipmentInfo a, EquipmentInfo b) {
        int ta = tierValue(a.getTier());
        int tb = tierValue(b.getTier());
        return Integer.compare(tb, ta); // T0优先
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

    private String buildStrategy(ShipInfo ship, ShipType type, String role) {
        StringBuilder sb = new StringBuilder();
        sb.append(ship.getName()).append("（").append(type.getDisplayName()).append("）的装备推荐思路：\n");
        switch (type) {
            case DESTROYER -> sb.append("驱逐以雷击和装填为核心，主炮选射速快的76mm火炮，鱼雷选磁性雷提高命中。设备根据定位选择机动或装填。");
            case LIGHT_CRUISER -> sb.append("轻巡根据定位选择：输出型选炮击+装填，辅助型选生存设备。防空高的轻巡可带防空炮。");
            case HEAVY_CRUISER, SUPER_CRUISER -> sb.append("重巡/超巡优先高炮击主炮，承伤型带舵机+维修工具，输出型带链式装弹机+火控。");
            case BATTLESHIP, BATTLE_CRUISER -> sb.append("战列/战巡优先高炮击主炮（科研炮最佳），设备选择命中+炮击。注意弹幕触发的主炮射速。");
            case AIRCRAFT_CARRIER, LIGHT_CARRIER -> sb.append("航母飞机配置：战斗机优先烈风/海大黄蜂制空，轰炸机选天雷/地狱俯冲者，鱼雷机选流星/梭鱼。设备优先液压弹射。");
            case SUBMARINE -> sb.append("潜艇优先高雷击鱼雷，设备选择装填+氧气。注意氧气槽和装填的平衡。");
            default -> sb.append("根据舰船定位选择装备，T0装备优先，其次考虑属性匹配度。");
        }
        if (role.contains("承伤")) {
            sb.append("\n该船定位包含承伤，务必装备高性能舵机+维修工具提高生存。");
        }
        if (role.contains("最强")) {
            sb.append("\n该船为顶级舰船，建议全T0装备以最大化性能。");
        }
        return sb.toString();
    }
}
