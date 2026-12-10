package com.example.venue.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionFormDTO {
    private Long id;                 // 空 = 新增，非空 = 修改

    @NotNull(message = "请选择所属场馆")
    private Long venueId;

    @NotNull(message = "请选择开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")   // 不加这行，前端传字符串会反序列化失败
    private LocalDateTime startTime;

    @NotNull(message = "请选择结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @NotNull(message = "请填写总配额")
    @Min(value = 1, message = "总配额至少 1")
    private Integer totalQuota;

    private Integer status;          // 1 启用 / 0 停售
}