package com.sx.smarttodo.controller;

import com.sx.smarttodo.common.Result;
import com.sx.smarttodo.common.SecurityUtil;
import com.sx.smarttodo.dto.StatusChangeDTO;
import com.sx.smarttodo.dto.TodoDTO;
import com.sx.smarttodo.dto.TodoQueryDTO;
import com.sx.smarttodo.service.TodoService;
import com.sx.smarttodo.vo.AiSuggestVO;
import com.sx.smarttodo.vo.TodoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public Result<Map<String, Object>> list(TodoQueryDTO query) {
        return Result.success(todoService.pageQuery(query,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    @PostMapping
    public Result<TodoVO> create(@Valid @RequestBody TodoDTO dto) {
        return Result.success("创建成功", todoService.create(dto, SecurityUtil.currentUserId()));
    }

    @GetMapping("/{id}")
    public Result<TodoVO> detail(@PathVariable Long id) {
        return Result.success(todoService.detail(id,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    @PutMapping("/{id}")
    public Result<TodoVO> update(@PathVariable Long id, @Valid @RequestBody TodoDTO dto) {
        return Result.success("更新成功", todoService.update(id, dto,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        todoService.delete(id, SecurityUtil.currentUserId(), SecurityUtil.isAdmin());
        return Result.success("删除成功", null);
    }

    @PutMapping("/{id}/status")
    public Result<TodoVO> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeDTO dto) {
        return Result.success("状态更新成功", todoService.changeStatus(id, dto,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    /** 状态快捷操作 */
    @PostMapping("/{id}/submit")
    public Result<TodoVO> submit(@PathVariable Long id) {
        StatusChangeDTO dto = new StatusChangeDTO();
        dto.setStatus("PENDING");
        return Result.success(todoService.changeStatus(id, dto,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    @PostMapping("/{id}/start")
    public Result<TodoVO> start(@PathVariable Long id) {
        StatusChangeDTO dto = new StatusChangeDTO();
        dto.setStatus("IN_PROGRESS");
        return Result.success(todoService.changeStatus(id, dto,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    @PostMapping("/{id}/complete")
    public Result<TodoVO> complete(@PathVariable Long id) {
        StatusChangeDTO dto = new StatusChangeDTO();
        dto.setStatus("COMPLETED");
        return Result.success(todoService.changeStatus(id, dto,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    @PostMapping("/{id}/archive")
    public Result<TodoVO> archive(@PathVariable Long id) {
        StatusChangeDTO dto = new StatusChangeDTO();
        dto.setStatus("ARCHIVED");
        return Result.success(todoService.changeStatus(id, dto,
                SecurityUtil.currentUserId(), SecurityUtil.isAdmin()));
    }

    @GetMapping("/ai/suggest")
    public Result<AiSuggestVO> aiSuggest(@RequestParam String title,
                                          @RequestParam(required = false) String description) {
        return Result.success(todoService.aiSuggest(title, description));
    }
}
