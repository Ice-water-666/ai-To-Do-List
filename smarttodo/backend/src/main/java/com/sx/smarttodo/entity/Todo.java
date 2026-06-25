package com.sx.smarttodo.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 待办事项实体
 *
 * 状态流转：DRAFT -> PENDING -> IN_PROGRESS -> COMPLETED -> ARCHIVED
 */
@Data
@TableName("todo")
public class Todo implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private Long categoryId;

    private Long userId;

    /** HIGH / MEDIUM / LOW */
    private String priority;

    /** DRAFT / PENDING / IN_PROGRESS / COMPLETED / ARCHIVED */
    private String status;

    private LocalDate dueDate;

    /** AI 推荐标签 */
    private String aiTag;

    /** AI 生成摘要 */
    private String aiSummary;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @JsonIgnore
    @TableLogic
    @TableField(select = false)
    private Integer deleted;
}
