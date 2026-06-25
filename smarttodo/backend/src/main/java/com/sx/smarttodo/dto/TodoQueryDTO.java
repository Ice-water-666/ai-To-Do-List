package com.sx.smarttodo.dto;

import lombok.Data;

@Data
public class TodoQueryDTO {

    /** 状态：DRAFT/PENDING/IN_PROGRESS/COMPLETED/ARCHIVED */
    private String status;

    /** 优先级：HIGH/MEDIUM/LOW */
    private String priority;

    private Long categoryId;

    private String keyword;

    private Long current = 1L;

    private Long size = 10L;
}
