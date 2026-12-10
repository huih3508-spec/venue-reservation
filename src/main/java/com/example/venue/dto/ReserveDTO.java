package com.example.venue.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReserveDTO {
    @NotNull(message = "请选择要预约的场次")
    private Long sessionId;
}