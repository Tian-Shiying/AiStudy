package com.example.demo.model.wiki;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 舰船类型枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ShipType {
    DESTROYER("驱逐", "前排"),
    LIGHT_CRUISER("轻巡", "前排"),
    HEAVY_CRUISER("重巡", "前排"),
    SUPER_CRUISER("超巡", "前排"),
    BATTLE_CRUISER("战巡", "后排"),
    BATTLESHIP("战列", "后排"),
    AVIATION_BATTLESHIP("航战", "后排"),
    AIRCRAFT_CARRIER("航母", "后排"),
    LIGHT_CARRIER("轻航", "后排"),
    SUBMARINE("潜艇", "潜艇"),
    SUBMARINE_CARRIER("潜母", "潜艇"),
    REPAIR_SHIP("维修", "后排"),
    MONITOR("重炮", "后排"),
    TRANSPORT("运输", "前排"),
    SAILING("风帆", "前排"),
    MUNITION_SHIP("运兵", "前排"),
    UNKNOWN("未知", "未知");

    private final String displayName;
    private final String position;

    public static ShipType fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (ShipType type : values()) {
            if (type.displayName.equals(name) || type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
