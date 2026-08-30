package com.example.demo.model.wuthering;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鸣潮属性（元素）枚举
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum Element {
    AERO("气动", "#4CAF50"),
    FUSION("热熔", "#F44336"),
    ELECTRO("导电", "#9C27B0"),
    GLACIO("冷凝", "#2196F3"),
    SPECTRO("衍射", "#FFEB3B", "#333"),
    HAVOC("湮灭", "#673AB7"),
    UNKNOWN("未知", "#9E9E9E");

    private final String displayName;
    private final String colorHex;
    private final String textColor;

    Element(String displayName, String colorHex) {
        this(displayName, colorHex, "#fff");
    }

    public static Element fromDisplayName(String name) {
        if (name == null || name.isBlank()) return null;
        for (Element e : values()) {
            if (e.displayName.equals(name) || e.name().equalsIgnoreCase(name)) {
                return e;
            }
        }
        return null;
    }
}
