package com.example.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.venue.dto.ReserveDTO;
import com.example.venue.entity.Reservation;
import com.example.venue.entity.User;
import com.example.venue.entity.VerifyCode;
import com.example.venue.mapper.ReservationMapper;
import com.example.venue.mapper.SessionMapper;
import com.example.venue.mapper.UserMapper;
import com.example.venue.mapper.VerifyCodeMapper;
import com.example.venue.service.ReservationService;
import com.example.venue.util.CodeUtil;
import com.example.venue.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {
    @Autowired
    private SessionMapper sessionMapper;  //调 `deductQuota` 扣名额、`backQuota` 还名额
    @Autowired
    private VerifyCodeMapper verifyCodeMapper;  //查码、插码、更新码状态
    @Autowired
    private CodeUtil codeUtil;  //生成随机核销码字符串
    @Autowired
    private UserMapper userMapper;

    //第一个方法：reserve（提交预约）
    @Transactional
    @Override
    public String reserve(Long userId, ReserveDTO dto){
        //防重复：同一用户同一场次，已有「待核销/已核销」的单就不许再下
        long exist = count(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .eq(Reservation::getSessionId, dto.getSessionId())
                .in(Reservation::getStatus, 0, 1));
        if (exist > 0) {
            throw new RuntimeException("您已预约过该场次，请勿重复下单");
        }

        //扣减名额
        int row = sessionMapper.deductQuota(dto.getSessionId());
        if(row == 0){
            throw new RuntimeException("库存不足或场次不可预约");
        }

        //创建订单
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setSessionId(dto.getSessionId());
        reservation.setStatus(0);
        reservation.setExpireTime(LocalDateTime.now().plusMinutes(30));
        save(reservation); //插入订单表。插入后，订单自增主键 id 会被 MP 回填到 "reservation.getId()"，下一步生成核销码要用到它。

        //生成核销码
        VerifyCode verifyCode = new VerifyCode();
        verifyCode.setCode(codeUtil.getVerifyCode());
        verifyCode.setReservationId(reservation.getId());
        verifyCode.setIsUsed(0);
        verifyCodeMapper.insert(verifyCode); //插入核销码表

        //回写订单上的核销码ID（原来漏了这一步，字段一直是null）
        reservation.setVerifyCodeId(verifyCode.getId());
        updateById(reservation);

        //返回核销码
        return verifyCode.getCode(); //核销码字符串返回给前端，用户到场出示这个码核销
    }

    //第二个方法：我的预约
    @Override
    public List<ReservationVO> listMy(Long userId) {
        return getBaseMapper().listMyReserve(userId);
    }

    //第三个方法：verifyCode（核销）
    @Transactional
    @Override
    public boolean verifyCode(String code, Long operatorId) {
        //只有商家(1)或管理员(2)能核销
        User operator = userMapper.selectById(operatorId);
        if (operator == null || operator.getRole() == null || operator.getRole() < 1) {
            throw new RuntimeException("无核销权限：仅商家或管理员可核销");
        }
        //查码（只用没用过的）
        VerifyCode verify = verifyCodeMapper.selectOne(new LambdaQueryWrapper<VerifyCode>()
                .eq(VerifyCode::getCode, code)
                .eq(VerifyCode::getIsUsed, 0));
        if (verify == null) {
            throw new RuntimeException("核销码无效或已被使用");
        }
        //查订单
        Reservation r = getById(verify.getReservationId());
        if (r == null) {
            throw new RuntimeException("核销码对应的订单不存在");
        }
        //状态必须是「待核销」，防止超时/取消的单被补核销
        if (r.getStatus() == null || r.getStatus() != 0) {
            throw new RuntimeException("该订单已" + statusText(r.getStatus()) + "，无法核销");
        }
        //过期时间校验（定时任务可能还没扫到）
        if (r.getExpireTime() != null && r.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("该预约已超时（30 分钟未核销），请重新预约");
        }
        //原子改码：并发下只有一个请求能成功
        if (verifyCodeMapper.markUsed(code) == 0) {
            throw new RuntimeException("该核销码刚刚已被使用");
        }
        //订单置为已核销
        r.setStatus(1);
        updateById(r);
        return true;
    }

    //第四个方法：取消预约
    @Override
    @Transactional
    public void cancel(Long userId, Long reservationId) {
        Reservation r = getById(reservationId);
        if (r == null || !r.getUserId().equals(userId)) {
            throw new RuntimeException("预约不存在或不属于你");
        }
        // 条件更新：只有「待核销」才取消得了，避免和核销/超时任务抢
        if (getBaseMapper().cancelIfPending(reservationId, userId) == 0) {
            throw new RuntimeException("该预约已无法取消（已核销/已超时/已取消）");
        }
        sessionMapper.backQuota(r.getSessionId());                 // 还名额
        verifyCodeMapper.invalidateByReservation(reservationId);   // 作废核销码
    }

    //第五个方法：releaseExpireReservation（释放超时订单）
    //这个方法由谁调用? 通常由"定时任务"（比如每分钟扫一次）触发，本类只提供清理逻辑，不自己定时。
    @Transactional
    @Override
    public void releaseExpireReservation() {
        List<Reservation> list = list(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, 0)
                .le(Reservation::getExpireTime, LocalDateTime.now())
                .last("LIMIT 200"));
        if (list.isEmpty()) {
            return;
        }
        for (Reservation r : list) {
            // 先抢状态，抢到才还名额；抢不到说明别人已经处理过
            if (getBaseMapper().closeIfPending(r.getId()) == 0) {
                continue;
            }
            sessionMapper.backQuota(r.getSessionId());
            verifyCodeMapper.invalidateByReservation(r.getId());
            log.info("超时预约 id={} 已释放名额", r.getId());
        }
    }

    private String statusText(Integer status) {
        return switch (status) {
            case 1 -> "核销";
            case 2 -> "超时释放";  
            case 3 -> "取消";
            default -> "处理";
        };
    }
}

//这是预约模块最复杂的实现类，
//三个方法分别负责：提交预约（扣名额+下订单+生成核销码）、扫码核销（验码+改状态）、释放超时订单（归还名额+改状态）
//涉及多张表联动，也是唯一用到事务的地方。
//第一个方法：
//扣名额（成功？）
//否 → 抛异常，事务回滚
//是 → 插订单 → 回填订单ID → 插核销码 → 返回码
//第二个方法：
//查码（存在且未用？）
//否 → return false
//是 → 码标记已用 + 写时间 → 订单改已核销 → return true
