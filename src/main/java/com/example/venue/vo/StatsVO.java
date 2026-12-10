package com.example.venue.vo;

import lombok.Data;

import java.util.List;

@Data
public class StatsVO {
    private long totalReservations;   // 今日预约总数
    private long verifiedCount;       // 今日核销数（按核销时间算）
    private long timeoutCount;        // 今日超时释放数
    private long cancelledCount;      // 今日取消数
    private double verifyRate;        // 核销率 %，保留 1 位小数
    private double timeoutRate;       // 超时率 %
    private long todayNewUsers;       // 今日新增用户
    private List<HotVenueVO> hotVenues;  // 热门场馆 Top5
}