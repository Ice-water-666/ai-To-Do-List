package com.sx.smarttodo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sx.smarttodo.dto.LoginDTO;
import com.sx.smarttodo.dto.RegisterDTO;
import com.sx.smarttodo.entity.User;
import com.sx.smarttodo.vo.LoginVO;

public interface UserService extends IService<User> {
    LoginVO register(RegisterDTO dto);
    LoginVO login(LoginDTO dto);
    User getCurrentUser(Long userId);
}
