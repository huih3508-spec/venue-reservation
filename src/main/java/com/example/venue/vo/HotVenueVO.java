package com.example.venue.vo;

import lombok.Data;

@Data
public class HotVenueVO {
    private String venueName;
    private Long cnt;      // 今日预约数
}