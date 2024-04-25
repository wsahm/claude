package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.pojo.entity.CommentInfo;
import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface CommentService {
    // 新增评论
    Result addComment(CommentInfo commentInfo);
    // 更新评论
    Result updateComment(CommentInfo commentInfo);
    // 删除评论
    Result deleteComment(String commentId);
    // 获取评论树
    Result getCommentTree(Map<String, Object> param);
}
