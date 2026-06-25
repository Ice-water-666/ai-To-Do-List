package com.sx.smarttodo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sx.smarttodo.dto.StatusChangeDTO;
import com.sx.smarttodo.dto.TodoDTO;
import com.sx.smarttodo.dto.TodoQueryDTO;
import com.sx.smarttodo.entity.Todo;
import com.sx.smarttodo.vo.AiSuggestVO;
import com.sx.smarttodo.vo.TodoVO;
import org.springframework.security.core.Authentication;

import java.util.Map;

public interface TodoService extends IService<Todo> {

    /**
     * 创建待办（默认 DRAFT 状态）
     */
    TodoVO create(TodoDTO dto, Long userId);

    /**
     * 更新待办基本信息
     */
    TodoVO update(Long id, TodoDTO dto, Long userId, boolean isAdmin);

    /**
     * 删除待办（带业务规则校验）
     */
    void delete(Long id, Long userId, boolean isAdmin);

    /**
     * 获取详情（含分类、用户名等扩展字段）
     */
    TodoVO detail(Long id, Long userId, boolean isAdmin);

    /**
     * 分页查询（普通用户只看自己）
     */
    Map<String, Object> pageQuery(TodoQueryDTO query, Long userId, boolean isAdmin);

    /**
     * 状态流转
     */
    TodoVO changeStatus(Long id, StatusChangeDTO dto, Long userId, boolean isAdmin);

    /**
     * AI 智能推荐
     */
    AiSuggestVO aiSuggest(String title, String description);
}
