package com.example.venue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.venue.entity.Reservation;
import com.example.venue.vo.ReservationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
    //我的预约：一次查齐, 场馆名 + 场次时间 + 核销码
    @Select("""
    SELECT 
        r.id              AS id,
        r.session_id      AS sessionId,
        v.name            AS venueName,
        v.address         AS venueAddress,
        s.start_time      AS startTime,
        s.end_time        AS endTime,
        r.status          AS status,
        vc.code           AS verifyCode,
        r.expire_time     AS expireTime,
        r.create_time     AS createTime
    FROM reservation r
    JOIN `session`  s  ON s.id = r.session_id 
    JOIN venue      v  ON v.id = s.venue_id
    LEFT JOIN verify_code vc ON vc.reservation_id = r.id
    WHERE r.user_id = #{userId}
    ORDER BY r.create_time DESC
    """)  //注意：session 是 mysql 关键字！所以写 `session` 加反引号，不然 SQL 报错
    List<ReservationVO> listMyReserve(@Param("userId") Long userId); //查到的每一行数据，自动装进ReservationVO，返回给Service，再给前端。

    //关闭预约：只有「待核销」才允许关闭，返回1 表示本次关闭成功（防重复释放名额）
    @Update("UPDATE reservation SET status = 2 WHERE id = #{id} AND status = 0")
    int closeIfPending(@Param("id") Long id); //返回int：影响行数，返回1 = 成功；返回0 = 失败（status 不是0，不让关闭）
                                              //作用：只有待核销状态，才允许关闭预约，防止重复操作、非法关闭。

    //取消预约：同时校验归属和状态
    @Update("UPDATE reservation SET status = 3 WHERE id = #{id} AND user_id = #{userId} AND status = 0")
    int cancelIfPending(@Param("id") Long id, @Param("userId") Long userId);
}
//联表查询：用 "Mybatis注解" 写联表SQL，一次性多表查询，组装 VO 返回前端；更新语句带上状态判断，实现"乐观锁防重复操作"，防止脏数据。
//@Param 绑定参数，名字要和SQL里 #{} 里面一致