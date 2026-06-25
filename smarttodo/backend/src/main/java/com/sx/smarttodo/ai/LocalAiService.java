package com.sx.smarttodo.ai;

import com.sx.smarttodo.vo.AiSuggestVO;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 默认 AI 实现：基于关键词的轻量级本地推荐。
 *
 * 生产环境可替换为对接通义千问 / DeepSeek / OpenAI 等大模型，
 * 实现类保持接口不变即可热替换。
 */
@Service
public class LocalAiService implements AiService {

    /** 标签 -> 关键词集合 */
    private static final Map<String, List<String>> TAG_KEYWORDS = new LinkedHashMap<>();
    static {
        TAG_KEYWORDS.put("工作", List.of("项目", "需求", "会议", "客户", "汇报", "周报", "代码", "bug", "上线", "部署", "kpi", "okr"));
        TAG_KEYWORDS.put("学习", List.of("课程", "论文", "读书", "笔记", "考试", "复习", "作业", "实验", "毕业", "考研", "英语"));
        TAG_KEYWORDS.put("生活", List.of("购物", "吃饭", "运动", "健身", "睡觉", "打扫", "快递", "水电", "房租"));
        TAG_KEYWORDS.put("健康", List.of("体检", "看病", "吃药", "复查", "医院", "锻炼", "跑步"));
        TAG_KEYWORDS.put("财务", List.of("账单", "还款", "信用卡", "理财", "工资", "报销", "发票", "缴费"));
    }

    /** 高优先级关键词 */
    private static final List<String> HIGH_KEYWORDS = List.of("紧急", "立刻", "马上", "今天", "asap", "urgent", "重要", "立刻处理", "立即");
    /** 低优先级关键词 */
    private static final List<String> LOW_KEYWORDS = List.of("有空", "不急", "随便", "有空再", "想到再说", "待定");

    @Override
    public AiSuggestVO suggest(String title, String description) {
        String text = ((title == null ? "" : title) + " " + (description == null ? "" : description)).toLowerCase();

        // 1. 分类
        String tag = guessTag(text);
        // 2. 优先级
        String priority = guessPriority(text);
        // 3. 摘要
        String summary = buildSummary(text);

        return new AiSuggestVO(tag, priority, summary);
    }

    @Override
    public List<Map<String, String>> getTagDictionary() {
        return TAG_KEYWORDS.entrySet().stream()
                .map(e -> Map.of("tag", e.getKey(), "keywords", String.join(",", e.getValue())))
                .toList();
    }

    private String guessTag(String text) {
        int bestScore = 0;
        String bestTag = "其他";
        for (Map.Entry<String, List<String>> e : TAG_KEYWORDS.entrySet()) {
            int score = 0;
            for (String kw : e.getValue()) {
                if (text.contains(kw.toLowerCase())) score++;
            }
            if (score > bestScore) {
                bestScore = score;
                bestTag = e.getKey();
            }
        }
        return bestTag;
    }

    private String guessPriority(String text) {
        for (String kw : HIGH_KEYWORDS) {
            if (text.contains(kw.toLowerCase())) return "HIGH";
        }
        for (String kw : LOW_KEYWORDS) {
            if (text.contains(kw.toLowerCase())) return "LOW";
        }
        return "MEDIUM";
    }

    private String buildSummary(String text) {
        String trimmed = text.trim().replaceAll("\\s+", " ");
        if (trimmed.length() <= 30) return trimmed;
        return trimmed.substring(0, 30) + "…";
    }
}
