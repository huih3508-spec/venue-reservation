package com.example.venue.vo;
import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String phone;
    private Integer role;   // 0 普通用户 / 1 商家 / 2 管理员
}
