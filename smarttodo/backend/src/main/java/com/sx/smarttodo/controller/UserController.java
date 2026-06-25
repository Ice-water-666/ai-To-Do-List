package com.sx.smarttodo.controller;

import com.sx.smarttodo.common.Result;
import com.sx.smarttodo.common.SecurityUtil;
import com.sx.smarttodo.entity.User;
import com.sx.smarttodo.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public Result<User> me() {
        return Result.success(userService.getCurrentUser(SecurityUtil.currentUserId()));
    }
}
