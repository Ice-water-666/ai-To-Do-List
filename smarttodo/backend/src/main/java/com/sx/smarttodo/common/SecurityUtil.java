package com.sx.smarttodo.common;

import com.sx.smarttodo.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具
 */
public class SecurityUtil {

    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser u)) {
            throw new BusinessException(401, "请先登录");
        }
        return u;
    }

    public static Long currentUserId() {
        return currentUser().getUserId();
    }

    public static boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(currentUser().getRole());
    }
}
