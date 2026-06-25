package com.sx.smarttodo.vo;

import com.sx.smarttodo.entity.Todo;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TodoVO extends Todo {

    private String username;
    private String categoryName;
    private String categoryColor;
    private String statusDesc;
    private String priorityDesc;
}
