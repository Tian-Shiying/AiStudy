package com.example.demo.model.wiki;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 舰船稀有度枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ShipRarity {
    NORMAL(1, "普通", "#a0a0a0", "N"),
    RARE(2, "稀有", "#4caf50", "R"),
    ELITE(3, "精锐", "#2196f3", "SR"),
    SUPER_RARE(4, "超稀有", "#ff9800", "SSR"),
    ULTRA_RARE(5, "海上传奇", "#e91e63", "UR"),
    PRIORITY(4, "最高方案", "#ff9800", "DR"),
    DECISIVE(5, "决战方案", "#e91e63", "UR"),
    COLLAB(4, "联动", "#9c27b0", "SSR"),
    META(4, "META", "#ff5722", "SSR"),
    UNKNOWN(0, "未知", "#999999", "?");

    private final int tier;
    private final String displayName;
    private final String colorHex;
    private final String shortName;

    /**
     * 按显示名称匹配（精确匹配，不识别 shortName）
     */
    public static ShipRarity fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (ShipRarity r : values()) {
            if (r.displayName.equals(name)) {
                return r;
            }
        }
        return null;
    }

    /**
     * 按简称匹配（如 "UR" / "SSR" / "DR"）。
     * 若有多个枚举共用同一简称（如 UR），返回枚举声明顺序中第一个。
     */
    public static ShipRarity fromShortName(String shortName) {
        if (shortName == null || shortName.isBlank()) return null;
        for (ShipRarity r : values()) {
            if (r.shortName.equalsIgnoreCase(shortName)) {
                return r;
            }
        }
        return null;
    }
}
