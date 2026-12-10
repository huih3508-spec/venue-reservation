package com.example.venue.controller;

import com.example.venue.common.Result;
import com.example.venue.config.JwtFilter;
import com.example.venue.dto.LoginDTO;
import com.example.venue.dto.RegisterDTO;
import com.example.venue.service.UserService;
import com.example.venue.vo.LoginVO;
import com.example.venue.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody RegisterDTO dto){
        userService.register(dto);
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto){
        return Result.success(userService.login(dto));
    }

    // 当前登录用户信息：前端拿 role 用（核销台显隐、管理端入口）
    @GetMapping("/me")
    public Result<UserVO> me(){
        Long uid = JwtFilter.userIdThreadLocal.get();
        return Result.success(userService.getMe(uid));
    }
}