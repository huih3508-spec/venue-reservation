package com.example.venue.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.venue.common.Result;
import com.example.venue.entity.Venue;
import com.example.venue.service.VenueService;
import com.example.venue.vo.VenueDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "场馆", description = "场馆列表 / 分页搜索 / 详情")
@RestController
@RequestMapping("/venue")
public class VenueController {

    @Autowired
    private VenueService venueService;

    @Operation(summary = "全部场馆（首页在用）")
    @GetMapping("/list")
    public Result<List<Venue>> listVenue() {
        return Result.success(venueService.listAllVenue());
    }

    @Operation(summary = "场馆分页 + 关键词搜索 + 分类筛选")
    @GetMapping("/page")
    public Result<Page<Venue>> pageVenue(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "12") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.success(venueService.pageVenue(page, size, keyword, category));
    }

    @Operation(summary = "场馆详情（含场次、评分均值、评论数）")
    @GetMapping("/detail/{id}")
    public Result<VenueDetailVO> detail(@PathVariable Long id) {
        return Result.success(venueService.getDetail(id));
    }
}