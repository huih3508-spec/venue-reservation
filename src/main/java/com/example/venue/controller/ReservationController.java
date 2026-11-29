package com.example.venue.controller;

import com.example.venue.common.Result;
import com.example.venue.config.JwtFilter;
import com.example.venue.dto.ReserveDTO;
import com.example.venue.dto.VerifyDTO;
import com.example.venue.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reserve")
public class ReservationController {
    @Autowired
    private ReservationService reservationService;

    @PostMapping("/create")
    public Result<String> reserve(@RequestBody ReserveDTO dto){
        Long uid = JwtFilter.userIdThreadLocal.get(); //这里调用的是类的静态字段，所以写法是 "JwtFilter.userIdThreadLocal"，不需要注入"JwtFilter"对象
        if(uid == null) return Result.fail(401, "未登录"); //包装一个失败响应，401 是 HTTP 标准的 "未认证" 状态码
        String code = reservationService.reserve(uid, dto); //注意：这里 uid 是后端从 ThreadLocal 取的，不是 dto 里的，符合 "身份后端取" 的原则
        return Result.success(code);
    }

    @PostMapping("/verify")
    public Result<String> verify(@RequestBody VerifyDTO dto){
        boolean ok = reservationService.verifyCode(dto.getCode());
        if(ok) return Result.success("核销成功");
        return Result.fail(400, "核销码无效或者已经核销");
    }
}
