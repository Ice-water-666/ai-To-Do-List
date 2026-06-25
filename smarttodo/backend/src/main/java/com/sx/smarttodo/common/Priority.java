package com.sx.smarttodo.common;

import lombok.Getter;

/**
 * 优先级枚举
 */
@Getter
public enum Priority {
    HIGH("HIGH", "高"),
    MEDIUM("MEDIUM", "中"),
    LOW("LOW", "低");

    private final String code;
    private final String desc;

    Priority(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static Priority of(String code) {
        if (code == null) return MEDIUM;
        for (Priority p : values()) {
            if (p.code.equalsIgnoreCase(code)) return p;
        }
        throw new BusinessException("未知优先级：" + code);
    }
}
