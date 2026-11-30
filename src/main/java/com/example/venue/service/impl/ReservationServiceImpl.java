package com.example.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.venue.dto.ReserveDTO;
import com.example.venue.entity.Reservation;
import com.example.venue.entity.VerifyCode;
import com.example.venue.mapper.ReservationMapper;
import com.example.venue.mapper.SessionMapper;
import com.example.venue.mapper.VerifyCodeMapper;
import com.example.venue.service.ReservationService;
import com.example.venue.util.CodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {
    @Autowired
    private SessionMapper sessionMapper;  //调 `deductQuota` 扣名额、`backQuota` 还名额
    @Autowired
    private VerifyCodeMapper verifyCodeMapper;  //查码、插码、更新码状态
    @Autowired
    private CodeUtil codeUtil;  //生成随机核销码字符串

    //第一个方法：reserve（提交预约）
    @Transactional
    @Override
    public String reserve(Long userId, ReserveDTO dto){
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
        //返回核销码
        return verifyCode.getCode(); //核销码字符串返回给前端，用户到场出示这个码核销
    }

    //第二个方法：verifyCode（核销）
    @Transactional
    @Override
    public boolean verifyCode(String code){
        //按码查未使用记录
        LambdaQueryWrapper<VerifyCode> codeWrapper = new LambdaQueryWrapper<>();
        codeWrapper.eq(VerifyCode::getCode, code).eq(VerifyCode::getIsUsed, 0);
        VerifyCode verify = verifyCodeMapper.selectOne(codeWrapper);
        if(verify == null) return false; //selectOne：查一条; 查不到（码不存在、或已被使用）直接 return fals，核销失败。
        //标记核销码已用
        verify.setIsUsed(1); //核销后设置状态为1（已用）
        verify.setUseTime(LocalDateTime.now()); //useTime 写当前时间：核销时间；
        verifyCodeMapper.updateById(verify); //updateById：按主键更新核销码记录。
        //更新订单状态
        Reservation reservation = getById(verify.getReservationId()); //verify.getReservationId()：从码上拿到关联订单ID; getById：查出订单
        reservation.setStatus(1); //订单 status 改为1：已核销
        updateById(reservation);  //`updateById：更新订单
        //返回结果
        return true;
    }

    //第三个方法：releaseExpireReservation（释放超时订单）
    //#这个方法由谁调用?
    //通常由"定时任务"（比如每分钟扫一次）触发，本类只提供清理逻辑，不自己定时。
    @Transactional
    @Override
    public void releaseExpireReservation(){
        //取当前时间
        LocalDateTime now = LocalDateTime.now();
        System.out.println("===== 定时任务：开始扫描超时预约 =====");
        //查待待核销且已过期的订单
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getStatus, 0).le(Reservation::getExpireTime, now); //status = 0：还是待核销; expire_time <= now：过期时间已到（"le"=less than or equal，小于等于）
        List<Reservation> list = list(wrapper);

        if(list.isEmpty()){
            System.out.println("本次没有超时预约");
            System.out.println("===== 本次扫描结束 =====");
            return;
        }

        //遍历逐个处理（for 循环）
        for(Reservation r: list){  //增强 for循环，遍历每条超时订单
            sessionMapper.backQuota(r.getSessionId()); //把这场次的名额加回去
            r.setStatus(2); //订单状态改为"超时释放"
            updateById(r); //更新订单
            System.out.println("超时预约id："+r.getId()+" 已释放名额");
        }
        System.out.println("===== 本次扫描结束 =====");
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
