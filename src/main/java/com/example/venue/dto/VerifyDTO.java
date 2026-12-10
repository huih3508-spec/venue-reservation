package com.example.venue.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyDTO {
    @NotBlank(message = "核销码不能为空")
    private String code;
}