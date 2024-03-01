package com.sunsheen.mom.base.source.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import com.sunsheen.mom.base.source.utils.Result;

import javax.annotation.Resource;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/comment")
public class CommentController {
    @Resource
    private CommentService commentService;

    @UserLoginToken
    @GetMapping("/getComment")
    public Result getCommentByLibIdAndType(@RequestParam String libId, @RequestParam String libType) {
        return commentService.getCommentByLibIdAndType(libId, libType);
    }

    @UserLoginToken
    @PostMapping("/insertComment")
    public Result insertComment(@RequestBody JSONObject paramJson, HttpServletRequest request) {
        return commentService.insertComment(paramJson, request);
    }
}
