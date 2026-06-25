package com.sx.smarttodo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sx.smarttodo.common.Result;
import com.sx.smarttodo.entity.User;
import com.sx.smarttodo.mapper.TodoMapper;
import com.sx.smarttodo.mapper.UserMapper;
import com.sx.smarttodo.service.TodoService;
import com.sx.smarttodo.dto.TodoQueryDTO;
import com.sx.smarttodo.vo.TodoVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserMapper userMapper;
    private final TodoService todoService;
    private final TodoMapper todoMapper;

    public AdminController(UserMapper userMapper, TodoService todoService, TodoMapper todoMapper) {
        this.userMapper = userMapper;
        this.todoService = todoService;
        this.todoMapper = todoMapper;
    }

    @GetMapping("/users")
    public Result<List<User>> users() {
        return Result.success(userMapper.selectList(null));
    }

    @GetMapping("/todos")
    public Result<Map<String, Object>> allTodos(TodoQueryDTO query) {
        return Result.success(todoService.pageQuery(query, null, true));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        List<com.sx.smarttodo.entity.Todo> all = todoMapper.selectList(null);
        Map<String, Object> map = new HashMap<>();
        map.put("total", all.size());
        map.put("draft", all.stream().filter(t -> "DRAFT".equals(t.getStatus())).count());
        map.put("pending", all.stream().filter(t -> "PENDING".equals(t.getStatus())).count());
        map.put("inProgress", all.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count());
        map.put("completed", all.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count());
        map.put("archived", all.stream().filter(t -> "ARCHIVED".equals(t.getStatus())).count());
        map.put("userCount", userMapper.selectCount(null));
        return Result.success(map);
    }
}
