package com.example.venue.vo;
import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private String username;
    private Integer role;   // 前端靠它决定"核销台"入口显不显示
}
