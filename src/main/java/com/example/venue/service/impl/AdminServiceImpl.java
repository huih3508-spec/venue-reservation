package com.example.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.venue.common.BizException;
import com.example.venue.dto.SessionFormDTO;
import com.example.venue.dto.VenueFormDTO;
import com.example.venue.entity.Reservation;
import com.example.venue.entity.Session;
import com.example.venue.entity.User;
import com.example.venue.entity.Venue;
import com.example.venue.mapper.ReservationMapper;
import com.example.venue.mapper.SessionMapper;
import com.example.venue.mapper.UserMapper;
import com.example.venue.mapper.VerifyCodeMapper;
import com.example.venue.mapper.VenueMapper;
import com.example.venue.service.AdminService;
import com.example.venue.util.AuthUtil;
import com.example.venue.vo.StatsVO;
import com.example.venue.vo.VerifyRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;git
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.example.venue.vo.UserVO;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired private VenueMapper venueMapper;
    @Autowired private SessionMapper sessionMapper;
    @Autowired private ReservationMapper reservationMapper;
    @Autowired private VerifyCodeMapper verifyCodeMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private AuthUtil authUtil;

    // ==================== 场馆 ====================

    @Override
    public List<Venue> listMyVenues() {
        User op = authUtil.requireMerchant();
        LambdaQueryWrapper<Venue> w = new LambdaQueryWrapper<>();
        if (op.getRole() != 2) {                 // 商家：只看自己的
            w.eq(Venue::getMerchantId, op.getId());
        }
        w.orderByAsc(Venue::getId);
        return venueMapper.selectList(w);
    }

    @Override
    @Transactional
    public Long saveVenue(VenueFormDTO dto) {
        User op = authUtil.requireMerchant();

        Venue v = new Venue();
        v.setId(dto.getId());
        v.setName(dto.getName());
        v.setAddress(dto.getAddress());
        v.setIntro(dto.getIntro());
        v.setCategory(dto.getCategory());
        v.setStatus(dto.getStatus());

        if (dto.getId() == null) {                       // 新增
            if (v.getStatus() == null) v.setStatus(1);
            // 管理员可以指定归属，商家只能挂自己名下
            v.setMerchantId(op.getRole() == 2 ? dto.getMerchantId() : op.getId());
            venueMapper.insert(v);
            return v.getId();
        }

        Venue old = venueMapper.selectById(dto.getId());
        authUtil.checkVenueOwner(old, op);               // 越权拦截

        // updateById 会忽略 null 字段，所以 status / merchantId 传 null 就表示"不改"
        if (op.getRole() == 2 && dto.getMerchantId() != null) {
            v.setMerchantId(dto.getMerchantId());
        }
        venueMapper.updateById(v);
        return v.getId();
    }

    @Override
    @Transactional
    public void deleteVenue(Long venueId) {
        User op = authUtil.requireMerchant();
        Venue old = venueMapper.selectById(venueId);
        authUtil.checkVenueOwner(old, op);

        long sessionCount = sessionMapper.selectCount(
                new LambdaQueryWrapper<Session>().eq(Session::getVenueId, venueId));
        if (sessionCount > 0) {
            throw new BizException(400,
                    "该场馆下还有 " + sessionCount + " 个场次，请先删场次，或把场馆状态改成「停业」");
        }
        venueMapper.deleteById(venueId);
    }

    // ==================== 场次 ====================

    @Override
    @Transactional
    public Long saveSession(SessionFormDTO dto) {
        User op = authUtil.requireMerchant();

        Venue venue = venueMapper.selectById(dto.getVenueId());
        authUtil.checkVenueOwner(venue, op);             // 只能给自己的场馆加场次

        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new BizException(400, "结束时间必须晚于开始时间");
        }

        if (dto.getId() == null) {                       // 新增
            Session s = new Session();
            s.setVenueId(dto.getVenueId());
            s.setStartTime(dto.getStartTime());
            s.setEndTime(dto.getEndTime());
            s.setTotalQuota(dto.getTotalQuota());
            s.setRemainQuota(dto.getTotalQuota());       // 新场次余量 = 总配额
            s.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            sessionMapper.insert(s);
            return s.getId();
        }

        // 修改：总配额不能改到比"已被预约数"还小，否则余量变负数
        Session old = sessionMapper.selectById(dto.getId());
        if (old == null) {
            throw new BizException(400, "场次不存在");
        }
        if (!old.getVenueId().equals(dto.getVenueId())) {
            throw new BizException(400, "场次所属场馆不可修改");
        }
        int booked = old.getTotalQuota() - old.getRemainQuota();
        if (dto.getTotalQuota() < booked) {
            throw new BizException(400, "已有 " + booked + " 个名额被预约，总配额不能小于 " + booked);
        }

        Session s = new Session();
        s.setId(dto.getId());
        s.setStartTime(dto.getStartTime());
        s.setEndTime(dto.getEndTime());
        s.setTotalQuota(dto.getTotalQuota());
        s.setRemainQuota(dto.getTotalQuota() - booked);  // 余量跟着重算
        s.setStatus(dto.getStatus());
        sessionMapper.updateById(s);
        return s.getId();
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId) {
        User op = authUtil.requireMerchant();
        Session s = sessionMapper.selectById(sessionId);
        if (s == null) {
            throw new BizException(400, "场次不存在");
        }
        authUtil.checkVenueOwner(venueMapper.selectById(s.getVenueId()), op);

        long booked = reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getSessionId, sessionId)
                .in(Reservation::getStatus, 0, 1));       // 待核销 + 已核销
        if (booked > 0) {
            throw new BizException(400,
                    "该场次已有 " + booked + " 笔有效预约，不能删除，请改为「停售」(status=0)");
        }
        sessionMapper.deleteById(sessionId);
    }

    // ==================== 看板 & 核销记录 ====================

    @Override
    public StatsVO todayStats() {
        User op = authUtil.requireMerchant();
        LocalDateTime start = LocalDate.now().atStartOfDay();

        long created   = reservationMapper.countCreatedAfter(start);
        long verified  = verifyCodeMapper.countVerifiedAfter(start);
        long timeout   = reservationMapper.countByStatusAfter(2, start);
        long cancelled = reservationMapper.countByStatusAfter(3, start);

        StatsVO vo = new StatsVO();
        vo.setTotalReservations(created);
        vo.setVerifiedCount(verified);
        vo.setTimeoutCount(timeout);
        vo.setCancelledCount(cancelled);
        vo.setVerifyRate(rate(verified, created));
        vo.setTimeoutRate(rate(timeout, created));
        vo.setTodayNewUsers(userMapper.countCreatedAfter(start));
        // 管理员看全平台，商家只看自己场馆
        vo.setHotVenues(reservationMapper.topVenues(start,
                op.getRole() == 2 ? null : op.getId()));
        return vo;
    }

    @Override
    public List<Session> listSessions(Long venueId) {
        User op = authUtil.requireMerchant();
        authUtil.checkVenueOwner(venueMapper.selectById(venueId), op);   // 越权拦截
        return sessionMapper.selectList(new LambdaQueryWrapper<Session>()
                .eq(Session::getVenueId, venueId)
                .orderByDesc(Session::getStartTime));
    }

    @Override
    public List<UserVO> listMerchants() {
        authUtil.requireAdmin();                                        // 只有管理员能看账号列表
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                        .ge(User::getRole, 1)                            // role >= 1：商家 + 管理员
                        .orderByAsc(User::getId))
                .stream()
                .map(u -> {
                    UserVO vo = new UserVO();
                    vo.setId(u.getId());
                    vo.setUsername(u.getUsername());
                    vo.setPhone(u.getPhone());
                    vo.setRole(u.getRole());
                    return vo;
                })
                .toList();
    }

    @Override
    public Page<VerifyRecordVO> pageVerifyRecords(long page, long size, Long venueId) {
        User op = authUtil.requireMerchant();
        long safeSize = Math.min(Math.max(size, 1), 100);
        Page<VerifyRecordVO> p = new Page<>(Math.max(page, 1), safeSize);

        if (op.getRole() == 2) {                       // 管理员：场馆可选
            return reservationMapper.pageVerifyRecords(p, venueId);
        }
        // 商家：先查自己名下场馆 id 列表，再按 IN 过滤
        List<Long> myVenueIds = venueMapper.selectList(new LambdaQueryWrapper<Venue>()
                        .select(Venue::getId)
                        .eq(Venue::getMerchantId, op.getId()))
                .stream().map(Venue::getId).toList();
        if (myVenueIds.isEmpty()) {
            return p;                                  // 没场馆 → 空页
        }
        if (venueId != null) {
            authUtil.checkVenueOwner(venueMapper.selectById(venueId), op);  // 越权拦截
            return reservationMapper.pageVerifyRecords(p, venueId);
        }
        return reservationMapper.pageVerifyRecordsOfVenues(p, myVenueIds);
    }

    private double rate(long part, long total) {
        if (total <= 0) return 0d;
        return Math.round(part * 1000.0 / total) / 10.0;   // 百分比，保留 1 位小数
    }
}