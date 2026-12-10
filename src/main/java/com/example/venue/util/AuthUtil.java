package com.example.venue.util;

import com.example.venue.common.BizException;
import com.example.venue.config.JwtFilter;
import com.example.venue.entity.User;
import com.example.venue.entity.Venue;
import com.example.venue.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 统一权限判定：
 *   role = 0 普通用户 / 1 商家 / 2 管理员
 *   越权一律抛 BizException(403)，由全局异常处理器变成 {"code":403,"msg":"..."}
 */
@Component
public class AuthUtil {

    @Autowired
    private UserMapper userMapper;

    /** 当前登录用户 id（JwtFilter 放进去的） */
    public Long currentUserId() {
        Long uid = JwtFilter.userIdThreadLocal.get();
        if (uid == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        return uid;
    }

    public User currentUser() {
        User u = userMapper.selectById(currentUserId());
        if (u == null) {
            throw new BizException(401, "用户不存在");
        }
        return u;
    }

    /** 必须是商家(1) 或 管理员(2) */
    public User requireMerchant() {
        User u = currentUser();
        if (u.getRole() == null || u.getRole() < 1) {
            throw new BizException(403, "需要商家或管理员权限");
        }
        return u;
    }

    /** 必须是管理员(2) */
    public User requireAdmin() {
        User u = currentUser();
        if (u.getRole() == null || u.getRole() != 2) {
            throw new BizException(403, "需要管理员权限");
        }
        return u;
    }

    /** 商家只能操作自己名下的场馆；管理员不受限 */
    public void checkVenueOwner(Venue venue, User operator) {
        if (venue == null) {
            throw new BizException(400, "场馆不存在");
        }
        if (operator.getRole() != null && operator.getRole() == 2) {
            return;
        }
        if (venue.getMerchantId() == null || !venue.getMerchantId().equals(operator.getId())) {
            throw new BizException(403, "无权操作其他商家的场馆");
        }
    }
}