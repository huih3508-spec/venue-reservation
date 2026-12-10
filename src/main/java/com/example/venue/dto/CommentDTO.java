package com.example.venue.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CommentDTO {
    @NotNull(message = "场馆不能为空")
    private Long venueId;

    @NotBlank(message = "评价内容不能为空")
    @Size(max = 500, message = "评价内容不能超过 500 字")
    private String content;

    @NotNull(message = "请给出评分")
    @Min(value = 1, message = "评分最低 1 星")
    @Max(value = 5, message = "评分最高 5 星")
    private Integer rating;
}