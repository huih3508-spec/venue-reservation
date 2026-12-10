package com.example.venue.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.venue.entity.VerifyCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface VerifyCodeMapper extends BaseMapper<VerifyCode> {
    //原子核销：WHERE 带 is_used = 0，并发下只有一个请求能改成功
    @Update("UPDATE verify_code SET is_used = 1, use_time = NOW() WHERE code = #{code} AND is_used = 0")
    int markUsed(@Param("code") String code);

    /** 作废某订单下的码（取消 / 超时释放时调用），is_used = 2 表示已作废 */
    @Update("UPDATE verify_code SET is_used = 2 WHERE reservation_id = #{reservationId} AND is_used = 0")
    int invalidateByReservation(@Param("reservationId") Long reservationId);

    // 今日核销数（按核销时间算，比按订单状态猜更准）
    @Select("SELECT COUNT(*) FROM verify_code WHERE is_used = 1 AND use_time >= #{start}")
    long countVerifiedAfter(@Param("start") LocalDateTime start);

}
