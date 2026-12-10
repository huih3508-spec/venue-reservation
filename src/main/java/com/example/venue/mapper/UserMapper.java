package com.example.venue.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.venue.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    // 今日新增用户
    @Select("SELECT COUNT(*) FROM user WHERE create_time >= #{start}")
    long countCreatedAfter(@Param("start") LocalDateTime start);
}
