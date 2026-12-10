package com.example.venue.vo;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReservationVO {
    private Long id;
    private Long sessionId;
    private String venueName;
    private String venueAddress;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private String verifyCode;  //核销码
    private LocalDateTime expireTime;
    private LocalDateTime createTime;
}
