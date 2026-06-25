package com.sx.smarttodo.controller;

import com.sx.smarttodo.common.Result;
import com.sx.smarttodo.common.SecurityUtil;
import com.sx.smarttodo.dto.LoginDTO;
import com.sx.smarttodo.dto.RegisterDTO;
import com.sx.smarttodo.entity.User;
import com.sx.smarttodo.service.UserService;
import com.sx.smarttodo.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success("注册成功", userService.register(dto));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success("登录成功", userService.login(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        // 无状态 JWT，前端清除 Token 即可
        return Result.success("已登出", null);
    }

    @GetMapping("/me")
    public Result<User> me() {
        return Result.success(userService.getCurrentUser(SecurityUtil.currentUserId()));
    }
}
