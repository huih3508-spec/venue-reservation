package com.example.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.venue.entity.Session;
import com.example.venue.entity.Venue;
import com.example.venue.mapper.CommentMapper;
import com.example.venue.mapper.SessionMapper;
import com.example.venue.mapper.VenueMapper;
import com.example.venue.service.VenueService;
import com.example.venue.vo.VenueDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VenueServiceImpl extends ServiceImpl<VenueMapper, Venue> implements VenueService {

    @Autowired
    private SessionMapper sessionMapper;
    @Autowired
    private CommentMapper commentMapper;

    @Override //标明这是重写接口里的方法，编译器会核对方法名、参数、返回值是否和接口一致
    public List<Venue> listAllVenue() {
        LambdaQueryWrapper<Venue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Venue::getStatus, 1);
        return list(wrapper);
    }

    @Override
    public Page<Venue> pageVenue(long page, long size, String keyword, String category) {
        // ① 兜底：页码最小 1，每页条数夹在 1~50（防止前端传 size=100000 拖垮库）
        long safePage = Math.max(page, 1);
        long safeSize = Math.min(Math.max(size, 1), 50);
        Page<Venue> p = new Page<>(safePage, safeSize);

        // ② 条件拼装：全部用 Lambda 字段引用，天然防 SQL 注入
        LambdaQueryWrapper<Venue> w = new LambdaQueryWrapper<>();
        w.eq(Venue::getStatus, 1);
        if (StringUtils.hasText(category)) {
            w.eq(Venue::getCategory, category.trim());
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            // and(...) 会包一层括号：AND (name like ? OR address like ? OR intro like ?)
            w.and(q -> q.like(Venue::getName, kw)
                    .or().like(Venue::getAddress, kw)
                    .or().like(Venue::getIntro, kw));
        }
        w.orderByAsc(Venue::getId);
        return page(p, w);
    }

    @Override
    public VenueDetailVO getDetail(Long venueId) {
        Venue venue = getById(venueId);
        if (venue == null) {
            throw new RuntimeException("场馆不存在");
        }
        VenueDetailVO vo = new VenueDetailVO();
        vo.setId(venue.getId());
        vo.setName(venue.getName());
        vo.setAddress(venue.getAddress());
        vo.setIntro(venue.getIntro());
        vo.setCategory(venue.getCategory());
        vo.setStatus(venue.getStatus());

        // 评分聚合：无评论时 SQL 里 COALESCE 会返回 0
        vo.setAvgRating(commentMapper.avgRating(venueId));
        vo.setCommentCount(commentMapper.countByVenue(venueId));

        // 只取"未开始且启用"的场次，最多 50 条，按时间正序
        List<Session> sessions = sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getVenueId, venueId)
                .eq(Session::getStatus, 1)
                .ge(Session::getStartTime, LocalDateTime.now())
                .orderByAsc(Session::getStartTime)
                .last("LIMIT 50"));
        vo.setSessions(sessions);
        return vo;
    }
}
