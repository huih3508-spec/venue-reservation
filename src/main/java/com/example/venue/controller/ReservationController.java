package com.example.venue.controller;

import com.example.venue.common.Result;
import com.example.venue.config.JwtFilter;
import com.example.venue.dto.ReserveDTO;
import com.example.venue.dto.VerifyDTO;
import com.example.venue.service.ReservationService;
import com.example.venue.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/reserve")
public class ReservationController {
    @Autowired
    private ReservationService reservationService;

    //提交预约，返回核销码
    @PostMapping("/create")
    public Result<String> reserve(@Valid @RequestBody ReserveDTO dto){
        Long uid = JwtFilter.userIdThreadLocal.get(); //这里调用的是类的静态字段，所以写法是 "JwtFilter.userIdThreadLocal"，不需要注入"JwtFilter"对象
        String code = reservationService.reserve(uid, dto); //注意：这里 uid 是后端从 ThreadLocal 取的，不是 dto 里的，符合 "身份后端取" 的原则
        return Result.success(code);
    }

    //我的预约（新增接口）
    @GetMapping("/my")
    public Result<List<ReservationVO>> myReserve(){
        Long uid = JwtFilter.userIdThreadLocal.get();
        return Result.success(reservationService.listMy(uid));
    }

    //核销：失败会抛异常，由全局异常处理器变成 {code:400,msg:"..."}
    @PostMapping("/verify")
    public Result<String> verify(@Valid @RequestBody VerifyDTO dto){
        Long uid = JwtFilter.userIdThreadLocal.get();
        reservationService.verifyCode(dto.getCode(), uid);
        return Result.success("核销成功");
    }

    //取消预约（新增接口）
    @PostMapping("cancel/{id}")
    public Result<String> cancel(@PathVariable Long id){
        Long uid = JwtFilter.userIdThreadLocal.get();
        reservationService.cancel(uid, id);
        return Result.success("已取消，名额已释放");
    }
}
