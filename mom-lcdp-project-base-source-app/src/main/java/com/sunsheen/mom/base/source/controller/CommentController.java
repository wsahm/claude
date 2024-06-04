package com.sunsheen.mom.base.source.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Comment;
import com.sunsheen.mom.base.source.service.impl.CommentService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @UserLoginToken
    @GetMapping("/getComment")
    public Result getCommentByLibIdAndType(@RequestParam("libId") String libId, @RequestParam("libType") String libType) {
        return commentService.getCommentByLibIdAndType(libId, libType);
    }

    @UserLoginToken
    @PostMapping("/insertComment")
    public Result insertComment(@RequestBody Comment comment, HttpServletRequest request) {
        return commentService.insertComment(comment, request);
    }
}
