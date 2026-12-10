package com.example.venue.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.venue.dto.ReserveDTO;
import com.example.venue.entity.Reservation;
import com.example.venue.vo.ReservationVO;
import java.util.List;

public interface ReservationService extends IService<Reservation> {
    String reserve(Long userId, ReserveDTO dto);  //提交预约
    List<ReservationVO> listMy(Long userId);  //我的预约
    boolean verifyCode(String code, Long operatorId);  //核销：多传一个操作人ID，服务层判断是不是商家/管理员
    void cancel(Long userId, Long reservationId);  //取消订单
    void releaseExpireReservation();  //超时释放
}
//这是"预约订单模块"的业务接口
//具体逻辑写在"ReservationServiceImpl"里。
//返回值void不返回数据，只执行动作
//方法名'releaseExpireReservation'释放超时未核销订单