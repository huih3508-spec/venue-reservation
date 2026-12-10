package com.example.venue.dto;
import lombok.Data;

@Data
public class CommentDTO {
    private Long venueId;
    private String content;
    private Integer rating; // 新增评分
}
