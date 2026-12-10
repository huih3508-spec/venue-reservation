package com.example.venue.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.venue.entity.Session;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param; //给方法参数起名字，SQL里用 #{名字} 取到它
import org.apache.ibatis.annotations.Update; //标记方法对应的是一条 UPDATE 修改语句

@Mapper
public interface SessionMapper extends BaseMapper<Session> { //remain_quota > 0 条件，是"防超卖的关键"; 为什么加"start_time > NOW()"：原来的SQL只判断"status=1"，已经开场的场次照样能被预约。
    @Update("UPDATE `session` SET remain_quota = remain_quota - 1 WHERE id = #{sessionId} AND status = 1 AND remain_quota > 0 AND start_time > NOW()") //扣减名额
    int deductQuota(@Param("sessionId") Long sessionId);

    @Update("UPDATE `session` SET remain_quota = remain_quota + 1 WHERE id = #{sessionId}" ) //恢复名额
    int backQuota(@Param("sessionId") Long sessionId);

}
