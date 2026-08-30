package com.example.demo.model.wuthering;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鸣潮装备类型枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum EchoType {
    ECHO_SET("声骸套装"),
    WEAPON("武器"),
    UNKNOWN("未知");

    private final String displayName;

    public static EchoType fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (EchoType t : values()) {
            if (t.displayName.equals(name) || t.name().equalsIgnoreCase(name)) {
                return t;
            }
        }
        return null;
    }
}
