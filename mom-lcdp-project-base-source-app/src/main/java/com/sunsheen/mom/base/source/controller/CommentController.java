package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.CommentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.pojo.entity.Comment;

import jakarta.servlet.http.HttpServletRequest;

@Tag(name = "构件评论管理")
@RestController
@CrossOrigin
@RequestMapping(path = "/comment")
public class CommentController {

    @Resource
    private CommentService commentService;

    @Operation(summary = "查询构件评论")
    @GetMapping("/getComment")
    public Restful getCommentByLibIdAndType(@RequestParam("libId") String libId, @RequestParam("libType") String libType) {
        return commentService.getCommentByLibIdAndType(libId, libType);
    }

    @Operation(summary = "插入构件评论")
    @PostMapping("/insertComment")
    public Restful insertComment(@RequestBody Comment comment, HttpServletRequest request) {
        return commentService.insertComment(comment, request);
    }
}
