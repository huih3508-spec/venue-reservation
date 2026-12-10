package com.example.venue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.venue.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    // 场馆平均评分，保留 1 位小数；没有评分时返回 0
    @Select("SELECT COALESCE(ROUND(AVG(rating), 1), 0) FROM comment " +
            "WHERE venue_id = #{venueId} AND rating IS NOT NULL")
    Double avgRating(@Param("venueId") Long venueId);

    // 场馆评论条数
    @Select("SELECT COUNT(*) FROM comment WHERE venue_id = #{venueId}")
    Long countByVenue(@Param("venueId") Long venueId);
}