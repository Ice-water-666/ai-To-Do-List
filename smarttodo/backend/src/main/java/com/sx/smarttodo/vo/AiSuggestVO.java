package com.sx.smarttodo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiSuggestVO {
    /** 推荐分类名称 */
    private String tag;
    /** 推荐优先级：HIGH/MEDIUM/LOW */
    private String priority;
    /** 推荐摘要 */
    private String summary;
}
