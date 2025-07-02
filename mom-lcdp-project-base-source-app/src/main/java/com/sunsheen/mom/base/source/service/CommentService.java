package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Comment;
import com.sunsheen.mom.common.pojo.Restful;
import jakarta.servlet.http.HttpServletRequest;

public interface CommentService {
    /**
     * 根据libId和libType获取评论
     * @param libId
     * @param libType
     * @return
     */
    Restful getCommentByLibIdAndType(String libId, String libType);

    /**
     * 添加评论
     * @param comment
     * @param request
     * @return
     */
    Restful insertComment(Comment comment, HttpServletRequest request);
}
