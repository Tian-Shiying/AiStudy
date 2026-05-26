package com.example.demo.model.wiki;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 舰船阵营枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ShipFaction {
    EAGLE_UNION("白鹰", "USS"),
    ROYAL_NAVY("皇家", "HMS"),
    SAKURA_EMPIRE("重樱", "IJN"),
    IRON_BLOOD("铁血", "KMS"),
    DRAGON_EMPERY("东煌", "ROC"),
    SARDINIA_EMPIRE("撒丁帝国", "RN"),
    NORTHERN_PARLIAMENT("北方联合", "SN"),
    IRIS_LIBRE("自由鸢尾", "FFNF"),
    VICHA_DOMINION("维希教廷", "MNF"),
    TULIP_KINGDOM("郁金王国", "HNLMS"),
    ASHES("余烬", "META"),
    HURRICANE("飓风", "HMS"),
    NEPTUNIA("海王星", "collab"),
    BILIBILI("哔哩哔哩", "collab"),
    UTAWARERUMONO("传颂之物", "collab"),
    KIZUNA_AI("绊爱", "collab"),
    DOAXVV("维纳斯假期", "collab"),
    IDOLMASTER("偶像大师", "collab"),
    SSSS("SSSS", "collab"),
    ATELIER_RYZA("莱莎", "collab"),
    SENRAN_KAGURA("闪乱神乐", "collab"),
    TO_LOVE_RU("出包王女", "collab"),
    BLACK_ROCK_SHOOTER("黑岩射手", "collab"),
    ATELIER_YUMIA("优米雅", "collab"),
    DANMACHI("地城邂逅", "collab"),
    DATE_A_LIVE("约会大作战", "collab"),
    OTHER("其他", ""),
    UNKNOWN("未知", "");

    private final String displayName;
    private final String prefix;

    public static ShipFaction fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (ShipFaction f : values()) {
            if (f.displayName.equals(name)) {
                return f;
            }
        }
        return null;
    }
}
