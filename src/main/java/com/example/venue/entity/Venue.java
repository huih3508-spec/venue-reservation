package com.example.venue.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("venue")
public class Venue {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String address;
    private String intro;
    private Integer status;
    private LocalDateTime createTime;
    private String category;
    private Long merchantId;   // 归属商家 user.id，NULL 表示平台直营
}
