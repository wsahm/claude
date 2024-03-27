package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {
    List<Comment> selectCommentByLibId(@Param("libId") String libId);

    int insertComment(Comment comment);

    int deleteCommentById(@Param("list") List<String> idList);

    int deleteCommentByLibId(@Param("list") List<String> idList);

    List<Comment> selectCommentByLibIdAndType(@Param("libId") String libId, @Param("libType") String libType);
}
