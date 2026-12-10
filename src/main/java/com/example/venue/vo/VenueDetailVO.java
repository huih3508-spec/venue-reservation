package com.example.venue.vo;

import com.example.venue.entity.Session;
import lombok.Data;

import java.util.List;

@Data
public class VenueDetailVO {
    private Long id;
    private String name;
    private String address;
    private String intro;
    private String category;
    private Integer status;
    private Double avgRating;        // 平均评分（0~5，保留 1 位小数）
    private Long commentCount;       // 评论条数
    private List<Session> sessions;  // 可预约的未来场次
}