package com.sx.smarttodo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StatusChangeDTO {

    @NotBlank(message = "目标状态不能为空")
    private String status;
}
