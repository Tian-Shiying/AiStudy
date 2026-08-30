package com.example.demo.service.azurlane;

import com.example.demo.model.wiki.*;
import com.example.demo.service.common.SceneBasedRecommendationEngine;
import com.example.demo.service.wiki.ShipDatabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 舰队编成推荐服务
 * 基于规则和内置知识推荐舰队编成
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FleetBuildService implements SceneBasedRecommendationEngine<String, FleetRecommendation> {

    private final ShipDatabaseService shipDb;

    @Override
    public FleetRecommendation recommend(String scene) {
        return switch (scene != null ? scene.toLowerCase() : "general") {
            case "boss", "bossfight", "boss_fight" -> recommendBoss();
            case "exp", "expedition", "farm", "farming" -> recommendFarming();
            case "exercise", "pvp" -> recommendExercise();
            case "sub", "submarine", "subfleet" -> recommendSub();
            default -> recommendGeneral();
        };
    }

    @Override
    public List<String> getSupportedScenes() {
        return List.of("general", "boss", "farming", "exercise", "sub");
    }

    /**
     * 通用推图编队
     */
    private FleetRecommendation recommendGeneral() {
        List<ShipInfo> front = new ArrayList<>();
        List<ShipInfo> back = new ArrayList<>();

        front.add(pickOne(findByRole("承伤"), 0));
        front.add(pickOne(findByRole("辅助"), 0));
        front.add(pickOne(findByRole("输出"), 1));

        back.add(pickOne(findByRole("旗舰"), 0));
        back.add(pickOne(findByRole("主力输出"), 0));
        back.add(pickOne(findByRole("奶航"), 0));

        return FleetRecommendation.builder()
                .name("通用推图编队")
                .scene("general")
                .sceneDesc("适合主线推图和日常活动，攻守兼备")
                .frontLine(front)
                .backLine(back)
                .equipmentTips(List.of(
                        "前排优先装备高性能舵机提高生存",
                        "承伤位推荐维修工具或珍珠之泪",
                        "后排旗舰推荐炮击装设备",
                        "奶航推荐液压弹射装置"
                ))
                .strategy("前排以承伤为核心，辅助和输出兼顾；后排以旗舰输出为主，奶航保障续航。" +
                        "遇到自爆船多的图，后排中间位可换成防空强的航母。")
                .build();
    }

    /**
     * BOSS战编队
     */
    private FleetRecommendation recommendBoss() {
        List<ShipInfo> front = new ArrayList<>();
        List<ShipInfo> back = new ArrayList<>();

        front.add(pickOne(findByRole("承伤"), 0));
        front.add(pickOne(findByRole("最强辅助"), 0));
        front.add(pickOne(findByRole("高输出驱逐"), 0));

        back.add(pickOne(findByRole("最强战列之一"), 0));
        back.add(pickOne(findByRole("最强航母之一"), 0));
        back.add(pickOne(findByRole("奶航"), 0));

        return FleetRecommendation.builder()
                .name("BOSS战爆发编队")
                .scene("boss")
                .sceneDesc("适合主线BOSS点和困难图BOSS，追求极限输出")
                .frontLine(front)
                .backLine(back)
                .equipmentTips(List.of(
                        "前排承伤位推荐珍珠之泪+高性能舵机",
                        "输出位推荐链式装弹机提升射速",
                        "后排旗舰推荐试作型三联装406mm/50主炮",
                        "航母推荐试作舰载型天雷+流星"
                ))
                .strategy("BOSS战追求极限输出。后排配置最强战列+最强航母，配合奶航续航。" +
                        "前排海伦娜提供雷达扫描增伤，承伤位确保生存，驱逐补充雷击。" +
                        "注意海伦娜的雷达扫描时机，尽量与后排空袭/主炮齐射同步。")
                .build();
    }

    /**
     * 低耗/刷图编队
     */
    private FleetRecommendation recommendFarming() {
        List<ShipInfo> front = new ArrayList<>();
        List<ShipInfo> back = new ArrayList<>();

        front.add(pickOne(findByRole("承伤"), 1));
        front.add(pickOne(findByType(ShipType.DESTROYER), 0));

        back.add(pickOne(findByType(ShipType.LIGHT_CARRIER), 0));

        return FleetRecommendation.builder()
                .name("低耗速刷编队")
                .scene("farming")
                .sceneDesc("适合低耗刷物资、刷经验，控制在平均油耗20以下")
                .frontLine(front)
                .backLine(back)
        .equipmentTips(List.of(
                        "前排低耗船装备灭火器应对点燃",
                        "后排零破卡萨布兰卡提供空域支援",
                        "推荐小海狸中队队徽增加航速",
                        "不需要追求T0装备，科技箱紫装即可"
                ))
                .strategy("低耗编队以省油为第一目标，前排使用零破驱逐/轻巡，后排使用零破轻航。" +
                        "装备方面不需要追求顶配，能过图即可。注意控制心情值。")
                .build();
    }

    /**
     * 演习/PVP编队
     */
    private FleetRecommendation recommendExercise() {
        List<ShipInfo> front = new ArrayList<>();
        List<ShipInfo> back = new ArrayList<>();

        front.add(pickOne(findByRole("承伤"), 0));
        front.add(pickOne(findByRole("防空辅助"), 0));
        front.add(pickOne(findByRole("最强驱逐之一"), 0));

        back.add(pickOne(findByRole("最强战列之一"), 0));
        back.add(pickOne(findByRole("最强航母之一"), 1));
        back.add(pickOne(findByRole("最强辅助航母"), 0));

        return FleetRecommendation.builder()
                .name("演习进攻编队")
                .scene("exercise")
                .sceneDesc("适合演习进攻，兼顾爆发和先手")
                .frontLine(front)
                .backLine(back)
                .equipmentTips(List.of(
                        "前排全部装备高性能舵机提高闪避",
                        "承伤位推荐防鱼雷隔舱",
                        "后排推荐SG雷达增加命中和机动",
                        "航母推荐烈风+海大黄蜂制空"
                ))
                .strategy("演习中先手很重要，后排双航母+战列确保制空和火力。" +
                        "前排需要高生存面对对方后排空袭，同时提供防空保护。" +
                        "可考虑将一艘航母换成预装填型，争取先手优势。")
                .build();
    }

    /**
     * 潜艇编队
     */
    private FleetRecommendation recommendSub() {
        List<ShipInfo> front = new ArrayList<>();
        List<ShipInfo> back = new ArrayList<>();

        front.add(pickOne(findByType(ShipType.SUBMARINE), 0));
        front.add(pickOne(findByType(ShipType.SUBMARINE), 1));
        front.add(pickOne(findByType(ShipType.SUBMARINE_CARRIER), 0));

        return FleetRecommendation.builder()
                .name("潜艇编队")
                .scene("sub")
                .sceneDesc("适合主线潜艇支援和潜艇图作战")
                .frontLine(front)
                .backLine(back)
                .equipmentTips(List.of(
                        "潜艇推荐五联装533mm磁性鱼雷",
                        "装填不足时可用链式装弹机",
                        "氧气不足推荐改良锅炉",
                        "潜艇航母装备通用潜艇装备"
                ))
                .strategy("潜艇编队主要用于主线支援和潜艇图。大青花鱼提供雷击输出，" +
                        "伊13提供辅助能力。注意潜艇氧气管理，及时召唤支援。" +
                        "装备优先鱼雷，其次装填和氧气。")
                .build();
    }

    // 辅助方法

    private List<ShipInfo> findByRole(String roleKeyword) {
        return shipDb.listAll().stream()
                .filter(s -> s.getRole() != null && s.getRole().contains(roleKeyword))
                .sorted((a, b) -> Integer.compare(b.getRarity().getTier(), a.getRarity().getTier()))
                .collect(Collectors.toList());
    }

    private List<ShipInfo> findByType(ShipType type) {
        return shipDb.listAll().stream()
                .filter(s -> s.getType() == type)
                .sorted((a, b) -> Integer.compare(b.getRarity().getTier(), a.getRarity().getTier()))
                .collect(Collectors.toList());
    }

    private ShipInfo pickOne(List<ShipInfo> list, int index) {
        if (list == null || list.isEmpty()) return null;
        return list.get(Math.min(index, list.size() - 1));
    }
}
