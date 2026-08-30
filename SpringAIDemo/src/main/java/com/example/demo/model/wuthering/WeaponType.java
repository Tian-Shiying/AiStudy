package com.example.demo.model.wuthering;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鸣潮武器类型枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum WeaponType {
    BROAD_BLADE("长刃"),
    SWORD("迅刀"),
    PISTOLS("佩枪"),
    GAUNTLETS("臂铠"),
    RECTIFIER("音感仪"),
    UNKNOWN("未知");

    private final String displayName;

    public static WeaponType fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (WeaponType t : values()) {
            if (t.displayName.equals(name) || t.name().equalsIgnoreCase(name)) {
                return t;
            }
        }
        return null;
    }
}
