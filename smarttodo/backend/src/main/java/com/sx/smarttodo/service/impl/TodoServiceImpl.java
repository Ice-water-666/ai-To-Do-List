package com.sx.smarttodo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sx.smarttodo.ai.AiService;
import com.sx.smarttodo.common.BusinessException;
import com.sx.smarttodo.common.Priority;
import com.sx.smarttodo.common.TodoStatus;
import com.sx.smarttodo.dto.StatusChangeDTO;
import com.sx.smarttodo.dto.TodoDTO;
import com.sx.smarttodo.dto.TodoQueryDTO;
import com.sx.smarttodo.entity.Category;
import com.sx.smarttodo.entity.OperationLog;
import com.sx.smarttodo.entity.Todo;
import com.sx.smarttodo.entity.User;
import com.sx.smarttodo.mapper.OperationLogMapper;
import com.sx.smarttodo.mapper.TodoMapper;
import com.sx.smarttodo.mapper.UserMapper;
import com.sx.smarttodo.mapper.CategoryMapper;
import com.sx.smarttodo.service.TodoService;
import com.sx.smarttodo.vo.AiSuggestVO;
import com.sx.smarttodo.vo.TodoVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TodoServiceImpl extends ServiceImpl<TodoMapper, Todo> implements TodoService {

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final OperationLogMapper operationLogMapper;
    private final AiService aiService;

    public TodoServiceImpl(UserMapper userMapper, CategoryMapper categoryMapper,
                           OperationLogMapper operationLogMapper, AiService aiService) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.operationLogMapper = operationLogMapper;
        this.aiService = aiService;
    }

    @Override
    public TodoVO create(TodoDTO dto, Long userId) {
        Todo todo = new Todo();
        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setCategoryId(dto.getCategoryId());
        todo.setUserId(userId);
        todo.setPriority(dto.getPriority() == null ? Priority.MEDIUM.getCode() : dto.getPriority());
        todo.setStatus(TodoStatus.DRAFT.getCode());
        todo.setDueDate(dto.getDueDate());
        save(todo);
        return toVO(todo, userId);
    }

    @Override
    public TodoVO update(Long id, TodoDTO dto, Long userId, boolean isAdmin) {
        Todo todo = checkAccessible(id, userId, isAdmin);
        // 只有 DRAFT 状态可编辑
        if (!TodoStatus.DRAFT.getCode().equals(todo.getStatus())) {
            throw new BusinessException("只有草稿状态的待办可编辑，请先撤回至草稿");
        }
        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setCategoryId(dto.getCategoryId());
        if (dto.getPriority() != null) todo.setPriority(dto.getPriority());
        todo.setDueDate(dto.getDueDate());
        updateById(todo);
        return toVO(todo, userId);
    }

    @Override
    public void delete(Long id, Long userId, boolean isAdmin) {
        Todo todo = checkAccessible(id, userId, isAdmin);
        // 进行中的待办不能直接删除
        if (TodoStatus.IN_PROGRESS.getCode().equals(todo.getStatus())) {
            throw new BusinessException("进行中的待办不能直接删除，请先完成或取消");
        }
        logOperation(userId, id, "DELETE", todo.getStatus(), null, "删除待办");
        removeById(id);
    }

    @Override
    public TodoVO detail(Long id, Long userId, boolean isAdmin) {
        Todo todo = checkAccessible(id, userId, isAdmin);
        return toVO(todo, userId);
    }

    @Override
    public Map<String, Object> pageQuery(TodoQueryDTO q, Long userId, boolean isAdmin) {
        LambdaQueryWrapper<Todo> wrapper = new LambdaQueryWrapper<>();
        // 普通用户只能查自己
        if (!isAdmin) {
            wrapper.eq(Todo::getUserId, userId);
        }
        if (q.getStatus() != null && !q.getStatus().isEmpty()) {
            wrapper.eq(Todo::getStatus, q.getStatus());
        }
        if (q.getPriority() != null && !q.getPriority().isEmpty()) {
            wrapper.eq(Todo::getPriority, q.getPriority());
        }
        if (q.getCategoryId() != null) {
            wrapper.eq(Todo::getCategoryId, q.getCategoryId());
        }
        if (q.getKeyword() != null && !q.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(Todo::getTitle, q.getKeyword())
                    .or().like(Todo::getDescription, q.getKeyword()));
        }
        wrapper.orderByDesc(Todo::getCreatedAt);

        Page<Todo> page = new Page<>(q.getCurrent(), q.getSize());
        page(page, wrapper);

        List<TodoVO> records = page.getRecords().stream()
                .map(t -> toVO(t, t.getUserId()))
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return result;
    }

    @Override
    public TodoVO changeStatus(Long id, StatusChangeDTO dto, Long userId, boolean isAdmin) {
        Todo todo = checkAccessible(id, userId, isAdmin);
        TodoStatus from = TodoStatus.of(todo.getStatus());
        TodoStatus to = TodoStatus.of(dto.getStatus());
        if (!from.canTransitionTo(to)) {
            throw new BusinessException("非法状态流转：" + from.getDesc() + " -> " + to.getDesc());
        }
        todo.setStatus(to.getCode());
        updateById(todo);
        logOperation(userId, id, "STATUS_" + to.getCode(), from.getCode(), to.getCode(), null);
        return toVO(todo, userId);
    }

    @Override
    public AiSuggestVO aiSuggest(String title, String description) {
        if (title == null || title.isEmpty()) {
            throw new BusinessException("标题不能为空");
        }
        return aiService.suggest(title, description);
    }

    /**
     * 校验用户是否有权访问（创建者或管理员）
     */
    private Todo checkAccessible(Long id, Long userId, boolean isAdmin) {
        Todo todo = getById(id);
        if (todo == null) throw new BusinessException("待办不存在");
        if (!isAdmin && !todo.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问该待办");
        }
        return todo;
    }

    private TodoVO toVO(Todo todo, Long currentUserId) {
        TodoVO vo = new TodoVO();
        vo.setId(todo.getId());
        vo.setTitle(todo.getTitle());
        vo.setDescription(todo.getDescription());
        vo.setCategoryId(todo.getCategoryId());
        vo.setUserId(todo.getUserId());
        vo.setPriority(todo.getPriority());
        vo.setStatus(todo.getStatus());
        vo.setDueDate(todo.getDueDate());
        vo.setAiTag(todo.getAiTag());
        vo.setAiSummary(todo.getAiSummary());
        vo.setCreatedAt(todo.getCreatedAt());
        vo.setUpdatedAt(todo.getUpdatedAt());

        vo.setStatusDesc(TodoStatus.of(todo.getStatus()).getDesc());
        vo.setPriorityDesc(Priority.of(todo.getPriority()).getDesc());

        if (todo.getUserId() != null) {
            User u = userMapper.selectById(todo.getUserId());
            if (u != null) vo.setUsername(u.getUsername());
        }
        if (todo.getCategoryId() != null) {
            Category c = categoryMapper.selectById(todo.getCategoryId());
            if (c != null) {
                vo.setCategoryName(c.getName());
                vo.setCategoryColor(c.getColor());
            }
        }
        return vo;
    }

    private void logOperation(Long userId, Long todoId, String action,
                              String fromStatus, String toStatus, String remark) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setTodoId(todoId);
        log.setAction(action);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setRemark(remark);
        log.setTimestamp(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}
