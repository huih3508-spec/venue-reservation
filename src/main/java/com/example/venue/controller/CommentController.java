package com.example.venue.controller;

import com.example.venue.common.Result;
import com.example.venue.config.JwtFilter;
import com.example.venue.dto.CommentDTO;
import com.example.venue.entity.Comment;
import com.example.venue.service.CommentService;
import com.example.venue.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    public Result<String> addComment(@Valid @RequestBody CommentDTO dto){
       Long uid = JwtFilter.userIdThreadLocal.get();
       if(uid == null) return Result.fail(401, "未登录");
       commentService.addComment(uid, dto);
       return Result.success("评论成功");
    }

    @GetMapping("/list/{venueId}")
    public Result<List<CommentVO>> getComment(@PathVariable Long venueId){
        return Result.success(commentService.getByVenueId(venueId));
    }
}
//这是评价模块的控制器，暴露两个接口：发表评价（POST，需登录）、按场馆查评价（GET，路径传场馆ID）。
//它把前面学过的知识点都用上了："@RequestBody"、"@PathVariable"、"ThreadLocal 取登录用户"、"统一Result包装"
