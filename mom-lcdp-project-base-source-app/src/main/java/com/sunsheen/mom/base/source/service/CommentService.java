package com.sunsheen.mom.base.source.service;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.dao.CommentMapper;
import com.sunsheen.mom.base.source.dao.UserMapper;
import com.sunsheen.mom.base.source.pojo.entity.Comment;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CommentService {
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private UserMapper userMapper;

    /**
     * @return result || created at 2023/10/9 10:17
     * @author WZY
     * @describe 根据库ID和类型获取评论
     * @params libId, libType
     */
    public Result getCommentByLibIdAndType(String libId, String libType) {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<Comment> commentList = commentMapper.selectCommentByLibIdAndType(libId, libType);
        if (!commentList.isEmpty()) {
            List<JSONObject> commentJsonList = new ArrayList<>();
            for (Comment comment : commentList) {
                User createdByInfo = userMapper.findByUserID(comment.getCreatedBy());
                JSONObject commentJson = (JSONObject) JSON.toJSON(comment);
                commentJson.put("createdByInfo", createdByInfo);
                commentJsonList.add(commentJson);
            }
            result.setData(commentJsonList);
            result.setCode(200);
            result.setMsg("查询成功");
        } else {
            result.setCode(200);
            result.setMsg("没有评论");
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/9 13:58
     * @author WZY
     * @describe 新增评论
     * @params paramJson
     */
    public Result insertComment(JSONObject paramJson, HttpServletRequest request) {
        Result result = new Result(500, "评论失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramJson.containsKey("libId") || paramJson.get("libId") == null || "".equals(paramJson.get("libId"))
                || !paramJson.containsKey("commContent") || paramJson.get("commContent") == null || "".equals(paramJson.get("commContent"))
                || !paramJson.containsKey("libType") || paramJson.get("libType") == null || "".equals(paramJson.get("libType"))) {
            result.setMsg("参数需要包含libId、libType与commContent且不能为空");
            return result;
        }
        Comment comment = new Comment();
        comment.setCommId(IdUtil.getSnowflakeNextIdStr());
        comment.setLibId(paramJson.getString("libId"));
        comment.setLibType(paramJson.getString("libType"));
        comment.setCommContent(paramJson.getString("commContent"));
        comment.setCreatedBy(user.getUserid());
        comment.setCreationIp(request.getRemoteAddr());
        if (commentMapper.insertComment(comment) > 0) {
            result.setCode(200);
            result.setMsg("评论成功");
        }
        return result;
    }
}
