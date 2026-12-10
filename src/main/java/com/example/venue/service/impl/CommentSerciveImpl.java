package com.example.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.venue.dto.CommentDTO;
import com.example.venue.entity.Comment;
import com.example.venue.entity.Reservation;
import com.example.venue.mapper.CommentMapper;
import com.example.venue.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentSerciveImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {
    @Autowired
    private ReservationServiceImpl reservationService;

    @Override
    public void addComment(Long userId, CommentDTO dto){
        // 查询：当前用户，在当前场馆，有没有【已核销 status=1】的预约记录
        boolean bought = reservationService.lambdaQuery()
                .eq(Reservation::getUserId, userId)
                .eq(Reservation::getStatus, 1)
                .inSql(Reservation::getSessionId,
                        "SELECT id FROM `session` WHERE venue_id = " + dto.getVenueId())
                .count() > 0;

        if (!bought) {
            throw new RuntimeException("只有到场核销过的用户才能评价该场馆");
        }

        // 校验通过，新增评论
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setVenueId(dto.getVenueId());
        comment.setContent(dto.getContent());
        // 新增这一行，把星级存入
        comment.setRating(dto.getRating());
        save(comment); //"save"：ServiceImpl 自带方法，执行 INSERT
    }  //为什么返回 void? : 发表评价只需要 "写入成功"，不需要把实体或编号返回给前端；失败由异常或全局处理兜底。

    @Override
    public List<Comment> getByVenueId(Long venueId){
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getVenueId, venueId);
        return list(wrapper);
    }
}
//这是评价模块的业务实现类，实现 CommentService 接口的两个方法：发表评价、按场馆查评价列表。它是最后一个Impl，结构和前面的"查询/写入"套路完全一致，没有引入新组件。