package com.sx.smarttodo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TodoDTO {

    @NotBlank(message = "标题不能为空")
    private String title;

    private String description;

    private Long categoryId;

    /** HIGH / MEDIUM / LOW */
    private String priority;

    private LocalDate dueDate;
}
