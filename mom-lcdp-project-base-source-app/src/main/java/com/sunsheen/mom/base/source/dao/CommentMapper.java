package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommentMapper {
    List<Comment> selectCommentByLibId(String libId);
    int insertComment(Comment comment);
    int deleteCommentById(List<String> idList);

    int deleteCommentByLibId(List<String> idList);

    List<Comment> selectCommentByLibIdAndType(String libId, String libType);
}
