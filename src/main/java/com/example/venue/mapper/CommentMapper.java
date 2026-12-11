package com.example.venue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.venue.entity.Comment;
import com.example.venue.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    // 场馆平均评分，保留 1 位小数；没有评分时返回 0
    @Select("SELECT COALESCE(ROUND(AVG(rating), 1), 0) FROM comment " +
            "WHERE venue_id = #{venueId} AND rating IS NOT NULL")
    Double avgRating(@Param("venueId") Long venueId);

    // 场馆评论条数
    @Select("SELECT COUNT(*) FROM comment WHERE venue_id = #{venueId}")
    Long countByVenue(@Param("venueId") Long venueId);

    // 场馆评价列表（带昵称），按时间倒序
    @Select("""
        SELECT c.id         AS id,
               c.user_id    AS userId,
               u.username   AS username,
               c.venue_id   AS venueId,
               c.content    AS content,
               c.rating     AS rating,
               c.create_time AS createTime
        FROM comment c
        LEFT JOIN user u ON u.id = c.user_id
        WHERE c.venue_id = #{venueId}
        ORDER BY c.create_time DESC
        """)
    List<CommentVO> listByVenueWithUser(@Param("venueId") Long venueId);
}