package com.example.venue.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VerifyRecordVO {
    private Long id;
    private Long venueId;
    private String venueName;
    private String username;      // 谁预约的
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private String verifyCode;
    private LocalDateTime useTime;    // 核销时间
    private LocalDateTime createTime;  // 下单时间
}