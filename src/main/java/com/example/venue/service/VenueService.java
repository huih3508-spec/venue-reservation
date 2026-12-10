package com.example.venue.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.venue.entity.Venue;
import com.example.venue.vo.VenueDetailVO;

import java.util.List;

public interface VenueService extends IService<Venue> {
    List<Venue> listAllVenue();   // 查全部场馆（前端首页在用，保留）

    Page<Venue> pageVenue(long page, long size, String keyword, String category); // 分页 + 搜索 + 分类

    VenueDetailVO getDetail(Long venueId);   // 场馆详情
}
//这是 "场馆模块" 的业务接口：声明 "能查询所有场馆"，
//具体查询逻辑写在后面的'VenueServiceImpl'实现类里。