package com.example.venue.controller;

import com.example.venue.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component  //标记这是一个Spring组件，启动时扫描注册成Bean; 定时任务类不是Controller、不是Service，用最通用的 '@Component' 即可
public class ReservationTask {
    @Autowired
    ReservationService reservationService;

    //@Scheduled 标记这个方法是一个定时任务
    @Scheduled(fixedRate = 60000) //fixedRate = 60000 每隔 60000毫秒执行一次，即 60秒/1分钟
    public void taskRelease(){  //void 无返回值，后台自动跑，不需要返回给谁
        reservationService.releaseExpireReservation(); //直接调 Service 的超时释放方法
    }
}
//这是定时任务类：每隔固定时间自动调用一次 "释放超时订单" 逻辑，不需要人工触发，也不需要 HTTP 请求。
//它负责把前面 'releaseExpireReservation()' 这个后台清理动作周期性跑起来。
//超时清理不能等用户操作，必须有一个后台任务周期性扫描：每隔一段时间查一次 "待核销且已过期" 的订单，批量释放。这个类就是干这件事的。