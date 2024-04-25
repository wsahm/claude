package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.pojo.entity.CommentInfo;
import com.sunsheen.mom.task.service.CommentService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/comment")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/add")
    public Result addComment(@RequestBody CommentInfo commentInfo) {
        return commentService.addComment(commentInfo);
    }

    @PutMapping("/update")
    public Result updateComment(@RequestBody CommentInfo commentInfo) {
        return commentService.updateComment(commentInfo);
    }

    @DeleteMapping("/delete")
    public Result deleteComment(@RequestParam(name = "commentId") String commentId) {
        return commentService.deleteComment(commentId);
    }

    @PostMapping("/commentTree")
    public Result getCommentTree(@RequestBody Map<String, Object> param) {
        return commentService.getCommentTree(param);
    }
}
