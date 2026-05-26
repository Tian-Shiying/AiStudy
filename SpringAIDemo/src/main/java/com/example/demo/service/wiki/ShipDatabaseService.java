package com.example.demo.service.wiki;

import com.example.demo.model.wiki.*;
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
 * 舰船内存数据库服务
 * 优先从 classpath 的 ships.json 加载，不存在则使用内置数据并自动导出
 */
@Slf4j
@Service
public class ShipDatabaseService {

    private final Map<String, ShipInfo> shipMap = new LinkedHashMap<>();

    @PostConstruct
    public void init() {
        boolean loaded = loadFromJson();
        if (!loaded) {
            loadCoreShips();
            exportToJson();
        }
        log.info("[ShipDB] 舰船数据库加载完成，共 {} 艘舰船", shipMap.size());
    }

    private boolean loadFromJson() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("ships.json")) {
            if (is == null) return false;
            ObjectMapper mapper = new ObjectMapper();
            List<ShipInfo> ships = mapper.readValue(is, new TypeReference<>() {});
            ships.forEach(s -> shipMap.put(s.getName(), s));
            return !shipMap.isEmpty();
        } catch (Exception e) {
            log.warn("[ShipDB] 从 JSON 加载失败: {}", e.getMessage());
            return false;
        }
    }

    private void exportToJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File target = new File("src/main/resources/ships.json");
            target.getParentFile().mkdirs();
            String json = mapper.writeValueAsString(listAll());
            Files.writeString(target.toPath(), json, StandardCharsets.UTF_8);
            log.info("[ShipDB] 已导出舰船数据到 {}", target.getAbsolutePath());
        } catch (Exception e) {
            log.error("[ShipDB] 导出 JSON 失败: {}", e.getMessage());
        }
    }

    private void loadCoreShips() {
        addShip("企业", ShipType.AIRCRAFT_CARRIER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造/主线3-4", "LuckyE", "空袭输出核心", "幻梦人", "石川由依", false, false, false, false);
        addShip("埃塞克斯", ShipType.AIRCRAFT_CARRIER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "善战之舰", "高输出航母", "Alphabet", "桥本千波", false, false, false, false);
        addShip("约克城II", ShipType.AIRCRAFT_CARRIER, ShipFaction.EAGLE_UNION, ShipRarity.ULTRA_RARE, "建造", "The Fighting Lady", "顶级辅助航母", "木shiyo", "优木加奈", false, false, false, false);
        addShip("萨拉托加", ShipType.AIRCRAFT_CARRIER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "初始选择/建造", "舰炮掩护", "萌新之友", "幻梦人", "上坂堇", true, false, false, false);
        addShip("新泽西", ShipType.BATTLESHIP, ShipFaction.EAGLE_UNION, ShipRarity.ULTRA_RARE, "建造", "花园", "最强战列之一", "Nineo", "富田美忧", false, false, false, false);
        addShip("华盛顿", ShipType.BATTLESHIP, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "可能性的动物", "自律优秀", "梦咲枫", "阿部里果", false, false, false, false);
        addShip("马萨诸塞", ShipType.BATTLESHIP, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "Big Seven", "高爆特化", "股间少女", "高桥李依", false, false, false, false);
        addShip("阿拉巴马", ShipType.BATTLESHIP, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "Lucky A", "输出稳定", "梦咲枫", "井上麻里奈", false, false, false, false);
        addShip("关岛", ShipType.SUPER_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.ULTRA_RARE, "建造", "先发制人", "顶级超巡", "云桑", "内田真礼", false, false, false, false);
        addShip("安克雷奇", ShipType.HEAVY_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.ULTRA_RARE, "科研", "迷雾中的一课", "顶级承伤", "猴妈", "日高里菜", false, true, false, false);
        addShip("阿拉斯加", ShipType.SUPER_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.ULTRA_RARE, "科研", "极光之耀", "强力超巡", "股间少女", "拝師みほ", false, true, false, false);
        addShip("旧金山", ShipType.HEAVY_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "Emerald Strait", "高生存重巡", "原子Dan", "内田彩", false, false, false, false);
        addShip("布莱默顿", ShipType.HEAVY_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "Teammate", "输出重巡", "Kincora", "巽悠衣子", false, false, false, false);
        addShip("巴尔的摩", ShipType.HEAVY_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "Terror of the Atlantic", "防空重巡", "木shiyo", "高桥未奈美", false, false, false, false);
        addShip("明尼阿波利斯", ShipType.HEAVY_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "将校啊", "高输出重巡", "股间少女", "嶋村侑", false, false, false, false);
        addShip("波特兰", ShipType.HEAVY_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造/主线", "所罗门的战神", "萌新之友/承伤", "妹酱", "吉冈香织", true, false, false, false);
        addShip("圣地亚哥", ShipType.LIGHT_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造/荣誉勋章", "我是NO.1", "最强防空", "梦咲枫", "伊藤明日香", true, false, false, false);
        addShip("海伦娜", ShipType.LIGHT_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造/主线", "雷达扫描", "最强辅助", "时辰", "中条智世", true, false, false, false);
        addShip("克利夫兰", ShipType.LIGHT_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造/主线", "强袭模式", "克爹", "猴妈", "堀笼沙耶", false, false, false, false);
        addShip("蒙彼利埃", ShipType.LIGHT_CRUISER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "所罗门的传说", "输出轻巡", "猴妈", "高桥未奈美", false, false, false, false);
        addShip("拉菲", ShipType.DESTROYER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "初始选择/建造", "所罗门的战神", "高输出驱逐", "梦咲枫", "长绳麻理亚", true, false, false, false);
        addShip("拉菲II", ShipType.DESTROYER, ShipFaction.EAGLE_UNION, ShipRarity.ULTRA_RARE, "建造", "战意激增", "最强驱逐之一", "梦咲枫", "长绳麻理亚", false, false, false, false);
        addShip("埃尔德里奇", ShipType.DESTROYER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "军需商店", "彩虹计划", "神级保命", "麻酱", "山本希望", false, false, false, false);
        addShip("艾伦·萨姆纳", ShipType.DESTROYER, ShipFaction.EAGLE_UNION, ShipRarity.SUPER_RARE, "建造", "31节伯克", "均衡驱逐", "NoriZC", "鬼头明里", false, false, false, false);
        addShip("光辉", ShipType.AIRCRAFT_CARRIER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "装甲空母", "护盾奶航", "QTGL", "雨宫天", false, false, false, false);
        addShip("可畏", ShipType.AIRCRAFT_CARRIER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "随姐姐们出击", "时停辅助", "智弘カネ", "内田真礼", false, false, false, false);
        addShip("半人马", ShipType.AIRCRAFT_CARRIER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "支援空母", "空袭引导", "我们的饭", "内田真礼", false, false, false, false);
        addShip("皇家方舟", ShipType.AIRCRAFT_CARRIER, ShipFaction.ROYAL_NAVY, ShipRarity.ELITE, "建造/主线", "剑鱼出击", "减速辅助", "swd3e2", "伊藤明日香", false, false, false, false);
        addShip("怨仇", ShipType.AIRCRAFT_CARRIER, ShipFaction.ROYAL_NAVY, ShipRarity.ULTRA_RARE, "建造", "对恶者的审判", "顶级辅助航母", "Nagu", "伊濑茉莉也", false, false, false, false);
        addShip("前卫", ShipType.BATTLESHIP, ShipFaction.ROYAL_NAVY, ShipRarity.ULTRA_RARE, "建造", "雷打不动的前卫", "最强辅助战列", "Nagu", "中岛爱", false, false, false, false);
        addShip("约克公爵", ShipType.BATTLESHIP, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "号令射击", "减速辅助", "梦咲枫", "中岛爱", false, false, false, false);
        addShip("君主", ShipType.BATTLESHIP, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "科研", "王者之睥睨", "高输出战列", "梦咲枫", "泽城美雪", false, true, false, false);
        addShip("胡德", ShipType.BATTLE_CRUISER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "皇家舰队的荣耀", "旗舰速射", "小原原原子Dan", "田中敦子", false, false, false, false);
        addShip("厌战·改", ShipType.BATTLESHIP, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造+改造", "神射手", "精准输出", "梦咲枫", "上坂堇", true, false, false, false);
        addShip("贝尔法斯特", ShipType.LIGHT_CRUISER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "燃烧号令", "高爆特化", "梦咲枫", "堀笼沙耶", false, false, false, false);
        addShip("天狼星", ShipType.LIGHT_CRUISER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "苍狼之印", "防空辅助", "梦咲枫", "青木瑠璃子", false, false, false, false);
        addShip("欧若拉", ShipType.LIGHT_CRUISER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "轻型建造", "银翼之盾", "闪避辅助", "梦咲枫", "榊原由依", false, false, false, false);
        addShip("普利茅斯", ShipType.LIGHT_CRUISER, ShipFaction.ROYAL_NAVY, ShipRarity.ULTRA_RARE, "科研", "对空警戒", "顶级辅助", "Nagu", "美波和嘉菜", false, true, false, false);
        addShip("卡律布狄斯", ShipType.LIGHT_CRUISER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "徘徊的混沌", "防空辅助", "YD", "绫濑有", false, false, false, false);
        addShip("标枪", ShipType.DESTROYER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "初始选择/建造", "强袭模式·EX", "高机动驱逐", "梦咲枫", "山本希望", true, false, false, false);
        addShip("贾维斯", ShipType.DESTROYER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "贾维斯航海长", "承伤驱逐", "Nagu", "冈咲美保", false, false, false, false);
        addShip("信浓", ShipType.AIRCRAFT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.ULTRA_RARE, "建造", "随伴之翼", "最强航母之一", "侑了个侑", "能登麻美子", false, false, false, false);
        addShip("白龙", ShipType.AIRCRAFT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.ULTRA_RARE, "科研", "天雷裁决", "高输出航母", "侑了个侑", "近藤玲奈", false, true, false, false);
        addShip("赤城", ShipType.AIRCRAFT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造/主线3-4", "先手必胜", "一航战", "梦咲枫", "中原麻衣", false, false, false, false);
        addShip("加贺", ShipType.AIRCRAFT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造/主线3-4", "先手必胜", "一航战", "梦咲枫", "井口裕香", false, false, false, false);
        addShip("翔鹤", ShipType.AIRCRAFT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "鹤之加护", "辅助航母", "Sky-FreeDom", "种田梨沙", false, false, false, false);
        addShip("瑞鹤", ShipType.AIRCRAFT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "五航战", "生存航母", "Sky-FreeDom", "种田梨沙", false, false, false, false);
        addShip("大凤", ShipType.AIRCRAFT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "命运之骰", "预装填航母", "木shiyo", "悠木碧", false, false, false, false);
        addShip("武藏", ShipType.BATTLESHIP, ShipFaction.SAKURA_EMPIRE, ShipRarity.ULTRA_RARE, "建造", "樱花的守护", "最强战列之一", "侑了个侑", "伊藤静", false, false, false, false);
        addShip("大和", ShipType.BATTLESHIP, ShipFaction.SAKURA_EMPIRE, ShipRarity.ULTRA_RARE, "建造", "世界最强", "顶级输出", "侑了个侑", "中原麻衣", false, false, false, false);
        addShip("长门", ShipType.BATTLESHIP, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "重樱舰队旗舰", "重樱旗舰拐", "梦咲枫", "久野美咲", false, false, false, false);
        addShip("天城", ShipType.BATTLE_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "运筹帷幄", "辅助战巡", "梦咲枫", "泽城美雪", false, false, false, false);
        addShip("出云", ShipType.BATTLESHIP, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "科研", "不灭之盾", "弹幕战列", "梦咲枫", "中原麻衣", false, true, false, false);
        addShip("吾妻", ShipType.SUPER_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.ULTRA_RARE, "科研", "千年之盾", "顶级承伤", "梦咲枫", "安野希世乃", false, true, false, false);
        addShip("云仙", ShipType.HEAVY_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.ULTRA_RARE, "建造", "仙之加护", "高输出重巡", "侑了个侑", "立花日菜", false, false, false, false);
        addShip("高雄", ShipType.HEAVY_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造/主线", "重点打击", "输出重巡", "木shiyo", "加隈亚衣", false, false, false, false);
        addShip("爱宕", ShipType.HEAVY_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "重点打击", "输出重巡", "木shiyo", "茅野爱衣", false, false, false, false);
        addShip("伊吹", ShipType.HEAVY_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "科研", "冰结之绊", "雷暴输出", "梦咲枫", "福圆美里", false, true, false, false);
        addShip("能代", ShipType.LIGHT_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "防空模式", "高生存轻巡", "Kincora", "伊波杏树", false, false, false, false);
        addShip("阿贺野", ShipType.LIGHT_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.ELITE, "建造", "阿贺野小队", "雷击轻巡", "梦咲枫", "茅野爱衣", false, false, false, false);
        addShip("酒匂", ShipType.LIGHT_CRUISER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "支援小队", "辅助轻巡", "梦咲枫", "富田美忧", false, false, false, false);
        addShip("岛风", ShipType.DESTROYER, ShipFaction.SAKURA_EMPIRE, ShipRarity.ULTRA_RARE, "建造", "风速", "最强驱逐", "梦咲枫", "早见沙织", false, false, false, false);
        addShip("绫波", ShipType.DESTROYER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造/主线", "鬼神演舞", "雷击天花板", "梦咲枫", "大地叶", true, false, false, false);
        addShip("雪风", ShipType.DESTROYER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "祥瑞御免", "幸运驱逐", "梦咲枫", "优木加奈", false, false, false, false);
        addShip("夕立", ShipType.DESTROYER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "打捞/建造", "所罗门的噩梦", "高输出驱逐", "梦咲枫", "高森奈津美", true, false, false, false);
        addShip("凉月", ShipType.DESTROYER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "凉月小队", "防空驱逐", "梦咲枫", "小松未可子", false, false, false, false);
        addShip("北风", ShipType.DESTROYER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "科研", "雷闪", "均衡驱逐", "梦咲枫", "鬼头明里", false, true, false, false);
        addShip("大青花鱼", ShipType.SUBMARINE, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "猎杀潜航", "高输出潜艇", "梦咲枫", "种崎敦美", false, false, false, false);
        addShip("伊13", ShipType.SUBMARINE_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "潜水航母", "辅助潜艇", "梦咲枫", "樱咲千依", false, false, false, false);
        addShip("腓特烈大帝", ShipType.BATTLESHIP, ShipFaction.IRON_BLOOD, ShipRarity.ULTRA_RARE, "科研", "混沌之宴", "最强战列之一", "股间少女", "生天目仁美", false, true, false, false);
        addShip("乌尔里希·冯·胡滕", ShipType.BATTLESHIP, ShipFaction.IRON_BLOOD, ShipRarity.ULTRA_RARE, "建造", "铁血之歌", "高输出战列", "股间少女", "山村响", false, false, false, false);
        addShip("俾斯麦", ShipType.BATTLESHIP, ShipFaction.IRON_BLOOD, ShipRarity.SUPER_RARE, "建造", "Wahrheit", "铁血旗舰", "木shiyo", "福原绫香", false, false, false, false);
        addShip("提尔比茨", ShipType.BATTLESHIP, ShipFaction.IRON_BLOOD, ShipRarity.SUPER_RARE, "建造", "孤立的北方女王", "北宅", "梦咲枫", "田中敦子", false, false, false, false);
        addShip("鲁普雷希特亲王", ShipType.BATTLESHIP, ShipFaction.IRON_BLOOD, ShipRarity.ULTRA_RARE, "建造", "铁血意志", "顶级输出", "Nagu", "加隈亚衣", false, false, false, false);
        addShip("埃吉尔", ShipType.SUPER_CRUISER, ShipFaction.IRON_BLOOD, ShipRarity.ULTRA_RARE, "科研", "吞噬之漩", "顶级承伤", "Kincora", "濑户麻沙美", false, true, false, false);
        addShip("欧根亲王", ShipType.HEAVY_CRUISER, ShipFaction.IRON_BLOOD, ShipRarity.SUPER_RARE, "签到/建造", "不屈之盾", "顶级承伤", "梦咲枫", "佐仓绫音", false, false, false, false);
        addShip("罗恩", ShipType.HEAVY_CRUISER, ShipFaction.IRON_BLOOD, ShipRarity.SUPER_RARE, "科研", "全弹发射", "均衡重巡", "梦咲枫", "佐藤聪美", false, true, false, false);
        addShip("海因里希亲王", ShipType.HEAVY_CRUISER, ShipFaction.IRON_BLOOD, ShipRarity.SUPER_RARE, "建造", "铁血之盾", "承伤重巡", "梦咲枫", "新田日和", false, false, false, false);
        addShip("美因茨", ShipType.LIGHT_CRUISER, ShipFaction.IRON_BLOOD, ShipRarity.SUPER_RARE, "科研", "莱茵之盾", "输出轻巡", "梦咲枫", "甲斐田裕子", false, true, false, false);
        addShip("Z23", ShipType.DESTROYER, ShipFaction.IRON_BLOOD, ShipRarity.ELITE, "初始选择/建造", "毁灭模式", "炮驱", "梦咲枫", "阿部里果", true, false, false, false);
        addShip("Z46", ShipType.DESTROYER, ShipFaction.IRON_BLOOD, ShipRarity.SUPER_RARE, "建造", "毁灭模式·原型", "高输出驱逐", "梦咲枫", "村川梨衣", false, false, false, false);
        addShip("Z52", ShipType.DESTROYER, ShipFaction.IRON_BLOOD, ShipRarity.ULTRA_RARE, "建造", "铁血先锋", "最强驱逐之一", "梦咲枫", "鬼头明里", false, false, false, false);
        addShip("逸仙", ShipType.LIGHT_CRUISER, ShipFaction.DRAGON_EMPERY, ShipRarity.SUPER_RARE, "轻型建造", "东煌之绊", "东煌核心", "云桑", "浅川悠", false, false, false, false);
        addShip("哈尔滨", ShipType.LIGHT_CRUISER, ShipFaction.DRAGON_EMPERY, ShipRarity.ULTRA_RARE, "科研", "冰城之焰", "高输出轻巡", "云桑", "近藤玲奈", false, true, false, false);
        addShip("镇海", ShipType.LIGHT_CARRIER, ShipFaction.DRAGON_EMPERY, ShipRarity.SUPER_RARE, "建造", "谋士", "辅助轻航", "云桑", "石川由依", false, false, false, false);
        addShip("鞍山", ShipType.DESTROYER, ShipFaction.DRAGON_EMPERY, ShipRarity.ELITE, "核心商店", "鞍山之刃", "导驱", "梦咲枫", "唐雅菁", true, false, false, false);
        addShip("长春", ShipType.DESTROYER, ShipFaction.DRAGON_EMPERY, ShipRarity.ELITE, "核心商店", "长春之刃", "导驱", "梦咲枫", "花玲", true, false, false, false);
        addShip("苏维埃罗西亚", ShipType.BATTLESHIP, ShipFaction.NORTHERN_PARLIAMENT, ShipRarity.SUPER_RARE, "建造", "北方联合的骄傲", "高输出战列", "股间少女", "濑户麻沙美", false, false, false, false);
        addShip("喀琅施塔得", ShipType.SUPER_CRUISER, ShipFaction.NORTHERN_PARLIAMENT, ShipRarity.ULTRA_RARE, "建造", "破冰者", "顶级超巡", "股间少女", "花泽香菜", false, false, false, false);
        addShip("伏尔加", ShipType.AIRCRAFT_CARRIER, ShipFaction.NORTHERN_PARLIAMENT, ShipRarity.SUPER_RARE, "建造", "空中支援", "奶航", "股间少女", "高野麻里佳", false, false, false, false);
        addShip("塔什干", ShipType.DESTROYER, ShipFaction.NORTHERN_PARLIAMENT, ShipRarity.SUPER_RARE, "建造", "天蓝色的巡洋舰", "高输出驱逐", "股间少女", "井泽诗织", false, false, false, false);
        addShip("阿芙乐尔", ShipType.LIGHT_CRUISER, ShipFaction.NORTHERN_PARLIAMENT, ShipRarity.SUPER_RARE, "周年活动", "曙光", "经验拐", "股间少女", "三宅麻理惠", false, false, false, false);
        addShip("基洛夫", ShipType.LIGHT_CRUISER, ShipFaction.NORTHERN_PARLIAMENT, ShipRarity.SUPER_RARE, "建造", "红色十月", "输出轻巡", "股间少女", "上坂堇", false, false, false, false);
        addShip("维托里奥·维内托", ShipType.BATTLESHIP, ShipFaction.SARDINIA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "撒丁的威光", "高输出战列", "股间少女", "能登麻美子", false, false, false, false);
        addShip("天鹰", ShipType.LIGHT_CARRIER, ShipFaction.SARDINIA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "鹰之翼", "奶航", "股间少女", "小清水亚美", false, false, false, false);
        addShip("罗马", ShipType.BATTLESHIP, ShipFaction.SARDINIA_EMPIRE, ShipRarity.ULTRA_RARE, "建造", "帝国之剑", "顶级输出", "股间少女", "富田美忧", false, false, false, false);
        addShip("拉斐尔", ShipType.BATTLESHIP, ShipFaction.SARDINIA_EMPIRE, ShipRarity.ULTRA_RARE, "建造", "文艺复兴", "高输出战列", "股间少女", "羊宫妃那", false, false, false, false);
        addShip("阿布鲁齐公爵", ShipType.LIGHT_CRUISER, ShipFaction.SARDINIA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "骑士之盾", "承伤轻巡", "股间少女", "中原麻衣", false, false, false, false);
        addShip("黎塞留", ShipType.BATTLESHIP, ShipFaction.IRIS_LIBRE, ShipRarity.SUPER_RARE, "建造", "鸢尾之辉", "鸢尾旗舰", "木shiyo", "井上麻里奈", false, false, false, false);
        addShip("让·巴尔", ShipType.BATTLESHIP, ShipFaction.VICHA_DOMINION, ShipRarity.SUPER_RARE, "建造", "海盗", "预装填战列", "木shiyo", "伊藤静", false, false, false, false);
        addShip("阿尔及利亚", ShipType.HEAVY_CRUISER, ShipFaction.VICHA_DOMINION, ShipRarity.SUPER_RARE, "建造", "护教骑士", "输出重巡", "木shiyo", "福原绫香", false, false, false, false);
        addShip("莫加多尔", ShipType.DESTROYER, ShipFaction.IRIS_LIBRE, ShipRarity.ULTRA_RARE, "建造", "风暴之子", "最强驱逐之一", "股间少女", "夏吉优子", false, false, false, false);
        addShip("圣女贞德", ShipType.LIGHT_CRUISER, ShipFaction.IRIS_LIBRE, ShipRarity.SUPER_RARE, "建造", "圣女的祈祷", "辅助轻巡", "木shiyo", "种崎敦美", false, false, false, false);
        addShip("独角兽", ShipType.LIGHT_CARRIER, ShipFaction.ROYAL_NAVY, ShipRarity.ELITE, "建造/主线", "支援空母", "最强奶航", "梦咲枫", "加隈亚衣", false, false, false, false);
        addShip("英仙座", ShipType.LIGHT_CARRIER, ShipFaction.ROYAL_NAVY, ShipRarity.SUPER_RARE, "建造", "翔翼的Talaria", "预装填奶航", "股间少女", "大空直美", false, false, false, false);
        addShip("龙凤", ShipType.LIGHT_CARRIER, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "建造", "龙凤之舞", "单体奶航", "梦咲枫", "洲崎绫", false, false, false, false);
        addShip("卡萨布兰卡", ShipType.LIGHT_CARRIER, ShipFaction.EAGLE_UNION, ShipRarity.RARE, "建造", "空域支援", "低耗辅助", "股间少女", "三宅麻理惠", false, false, false, false);
        addShip("明石", ShipType.REPAIR_SHIP, ShipFaction.SAKURA_EMPIRE, ShipRarity.SUPER_RARE, "任务/建造", "应急维修", "维修舰", "梦咲枫", "上坂堇", false, false, false, false);
    }

    private void addShip(String name, ShipType type, ShipFaction faction, ShipRarity rarity,
                         String obtainMethod, String skillName, String role,
                         String artist, String cv, boolean retrofittable,
                         boolean research, boolean meta, boolean collab) {
        ShipInfo ship = ShipInfo.builder()
                .name(name)
                .type(type)
                .faction(faction)
                .rarity(rarity)
                .obtainMethod(obtainMethod)
                .skills(List.of(skillName))
                .skillDesc(role)
                .role(role)
                .artist(artist)
                .cv(cv)
                .retrofittable(retrofittable)
                .research(research)
                .meta(meta)
                .collab(collab)
                .wikiUrl(buildWikiUrl(name))
                .build();
        shipMap.put(name, ship);
    }

    private String buildWikiUrl(String name) {
        try {
            return "https://wiki.biligame.com/blhx/" +
                    java.net.URLEncoder.encode(name, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "https://wiki.biligame.com/blhx/" + name;
        }
    }

    public List<ShipInfo> listAll() {
        return new ArrayList<>(shipMap.values());
    }

    public Optional<ShipInfo> findByName(String name) {
        return Optional.ofNullable(shipMap.get(name));
    }

    public List<ShipInfo> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return listAll();
        String lower = keyword.toLowerCase();
        return shipMap.values().stream()
                .filter(s -> s.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<ShipInfo> query(ShipQuery query) {
        return shipMap.values().stream()
                .filter(s -> query.getKeyword() == null || s.getName().contains(query.getKeyword()))
                .filter(s -> query.getType() == null || s.getType() == query.getType())
                .filter(s -> query.getFaction() == null || s.getFaction() == query.getFaction())
                .filter(s -> query.getRarity() == null || s.getRarity() == query.getRarity())
                .filter(s -> query.getBuildable() == null || !query.getBuildable() || s.getObtainMethod().contains("建造"))
                .sorted(getComparator(query.getSortBy()))
                .collect(Collectors.toList());
    }

    private Comparator<ShipInfo> getComparator(String sortBy) {
        return switch (sortBy) {
            case "name" -> Comparator.comparing(ShipInfo::getName);
            case "type" -> Comparator.comparing(ShipInfo::getType);
            case "faction" -> Comparator.comparing(ShipInfo::getFaction);
            default -> Comparator.comparingInt((ShipInfo s) -> -s.getRarity().getTier());
        };
    }

    public List<ShipInfo> findByType(ShipType type) {
        return shipMap.values().stream()
                .filter(s -> s.getType() == type)
                .collect(Collectors.toList());
    }

    public List<ShipInfo> findByFaction(ShipFaction faction) {
        return shipMap.values().stream()
                .filter(s -> s.getFaction() == faction)
                .collect(Collectors.toList());
    }

    public int count() {
        return shipMap.size();
    }
}
