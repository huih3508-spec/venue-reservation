package com.example.venue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VenueFormDTO {
    private Long id;                 // 空 = 新增，非空 = 修改

    @NotBlank(message = "场馆名称不能为空")
    @Size(max = 100, message = "场馆名称不能超过 100 字")
    private String name;

    @Size(max = 200, message = "地址不能超过 200 字")
    private String address;

    @Size(max = 500, message = "简介不能超过 500 字")
    private String intro;

    private String category;         // 羽毛球 / 游泳 / ...

    private Integer status;          // 1 营业 / 0 停业；新增时不传默认 1

    private Long merchantId;         // 只有管理员能指定归属商家
}