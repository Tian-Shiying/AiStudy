package com.example.demo.model.wuthering;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鸣潮角色定位枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum Role {
    MAIN_DPS("主C", "主力输出"),
    SUB_DPS("副C", "协同输出/速切"),
    HEALER("治疗", "奶妈/生存保障"),
    SUPPORT("辅助", "增伤/减抗/充能"),
    UNKNOWN("未知", "");

    private final String displayName;
    private final String desc;

    public static Role fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (Role r : values()) {
            if (r.displayName.equals(name) || r.name().equalsIgnoreCase(name)) {
                return r;
            }
        }
        return null;
    }
}
