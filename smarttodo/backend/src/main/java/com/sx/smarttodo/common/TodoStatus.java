package com.sx.smarttodo.common;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 待办状态枚举
 * DRAFT -> PENDING -> IN_PROGRESS -> COMPLETED -> ARCHIVED
 */
@Getter
public enum TodoStatus {

    DRAFT("DRAFT", "草稿"),
    PENDING("PENDING", "待分配"),
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    COMPLETED("COMPLETED", "已完成"),
    ARCHIVED("ARCHIVED", "已归档");

    private final String code;
    private final String desc;

    TodoStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 合法状态流转图
     */
    private static final Map<TodoStatus, Set<TodoStatus>> TRANSITIONS = Map.of(
            DRAFT, Set.of(PENDING),
            PENDING, Set.of(IN_PROGRESS, DRAFT),
            IN_PROGRESS, Set.of(COMPLETED, PENDING),
            COMPLETED, Set.of(ARCHIVED),
            ARCHIVED, Set.of()
    );

    public static TodoStatus of(String code) {
        return Arrays.stream(values())
                .filter(s -> s.code.equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new BusinessException("未知状态：" + code));
    }

    public boolean canTransitionTo(TodoStatus target) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }

    public static Set<String> allCodes() {
        return Arrays.stream(values()).map(TodoStatus::getCode).collect(Collectors.toSet());
    }
}
