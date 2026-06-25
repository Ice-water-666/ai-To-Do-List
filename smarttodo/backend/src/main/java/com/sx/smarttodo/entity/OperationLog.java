package com.sx.smarttodo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志
 */
@Data
@TableName("operation_log")
public class OperationLog implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long todoId;

    /** CREATE / SUBMIT / START / COMPLETE / ARCHIVE / DELETE / UPDATE */
    private String action;

    /** 操作前状态 */
    private String fromStatus;

    /** 操作后状态 */
    private String toStatus;

    private String remark;

    private LocalDateTime timestamp;
}
