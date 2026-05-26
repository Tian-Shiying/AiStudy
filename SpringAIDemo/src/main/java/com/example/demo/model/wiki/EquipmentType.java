package com.example.demo.model.wiki;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 装备类型枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum EquipmentType {
    MAIN_GUN_DD("驱逐主炮", "舰炮"),
    MAIN_GUN_CL("轻巡主炮", "舰炮"),
    MAIN_GUN_CA("重巡主炮", "舰炮"),
    MAIN_GUN_BB("战列主炮", "舰炮"),
    SECONDARY_GUN("副炮", "舰炮"),
    TORPEDO("鱼雷", "鱼雷"),
    ANTI_AIR("防空炮", "防空炮"),
    FIGHTER("战斗机", "舰载机"),
    DIVE_BOMBER("轰炸机", "舰载机"),
    TORPEDO_BOMBER("鱼雷机", "舰载机"),
    SEAPLANE("水上机", "舰载机"),
    DEVICE("设备", "设备"),
    AUXILIARY("辅助装备", "设备"),
    UNKNOWN("未知", "未知");

    private final String displayName;
    private final String category;

    public static EquipmentType fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (EquipmentType t : values()) {
            if (t.displayName.equals(name)) {
                return t;
            }
        }
        return null;
    }
}
