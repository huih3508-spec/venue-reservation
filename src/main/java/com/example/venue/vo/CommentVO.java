package com.example.venue.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long id;
    private Long userId;
    private String username;      // 联 user 表拿到昵称
    private Long venueId;
    private String content;
    private Integer rating;
    private LocalDateTime createTime;
}