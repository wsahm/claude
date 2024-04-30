package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.CommentInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper {
    // 新增评论
    int addComment(CommentInfo commentInfo);
    // 更新评论
    int updateComment(CommentInfo commentInfo);
    // 删除评论
    int deleteComment(String commentId);
    // 根据评论ID查询评论
    CommentInfo getCommentById(String commentId);
    // 获取评论ID
    String getCommentId(Map<String, Object> param);
    // 获取评论树
    List<CommentInfo> getCommentTree(String commentId);
}
