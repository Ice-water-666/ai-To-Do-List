package com.sx.smarttodo.ai;

import com.sx.smarttodo.vo.AiSuggestVO;

import java.util.List;
import java.util.Map;

/**
 * AI 服务接口
 * 真实环境可对接通义千问/OpenAI 等大模型，
 * 本项目默认提供基于关键词匹配的本地实现，便于无网络环境下演示。
 */
public interface AiService {

    /**
     * 根据标题和描述，返回分类标签、优先级与摘要建议
     */
    AiSuggestVO suggest(String title, String description);

    /**
     * 标签词典（可由实现类维护）
     */
    List<Map<String, String>> getTagDictionary();
}
