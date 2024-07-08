package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.jfids.das.spring.iam.client.model.Account;
import com.sunsheen.mom.task.dao.CommentMapper;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.pojo.entity.CommentInfo;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.CommentService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class CommentServiceImpl implements CommentService {
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private DasIamApi dasIamApi;

    @Override
    public Result addComment(CommentInfo commentInfo) {
        Result result = new Result(500, "新增失败", null);
        try {
            TableNameEnum relateTableName = TableNameEnum.valueOf(commentInfo.getRelateTableName());
            String commentAccount = commentInfo.getCommentAccount();
            ResponseEntity<String> userEntity = dasIamApi.getUser(commentAccount, "");
            if (userEntity.getStatusCode().value() != HttpStatus.OK.value()) {
                throw new RuntimeException("获取用户信息失败");
            }
            String body = userEntity.getBody();
            JSONObject jsonObject = JSONObject.parseObject(body);
            JSONObject dataObject = jsonObject.getJSONObject("data");
            Account commentUser = JSONObject.toJavaObject(dataObject, Account.class);
            String commentName = commentUser.getName();
            commentInfo.setCommentName(commentName);
            commentInfo.setRelateTableName(relateTableName.getValue());
            String commentContent = Base64.getEncoder().encodeToString(commentInfo.getCommentContent().getBytes());
            commentInfo.setCommentContent(commentContent);
            commentInfo.setCommentId(IdUtil.getSnowflakeNextIdStr());
            commentInfo.setCommentTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            if (commentInfo.getCommentParentId() == null || commentInfo.getCommentParentId().isEmpty()) {
                commentInfo.setCommentParentId(null);
            } else {
                CommentInfo parentComment = commentMapper.getCommentById(commentInfo.getCommentParentId());
                commentInfo.setCommentParentId(parentComment.getCommentId());
                commentInfo.setCommentParentAccount(parentComment.getCommentAccount());
                commentInfo.setCommentParentName(parentComment.getCommentName());
            }
            if (commentMapper.addComment(commentInfo) > 0) {
                result.setCode(200);
                result.setMsg("新增成功");
            }
            return result;
        } catch (IllegalArgumentException e) {
            result.setMsg("关联表名错误");
            return result;
        }
    }

    @Override
    public Result updateComment(CommentInfo commentInfo) {
        Result result = new Result(500, "更新失败", null);
        String commentContent = Base64.getEncoder().encodeToString(commentInfo.getCommentContent().getBytes());
        commentInfo.setCommentContent(commentContent);
        if (commentMapper.updateComment(commentInfo) > 0) {
            result.setCode(200);
            result.setMsg("更新成功");
        }
        return result;
    }

    @Override
    public Result deleteComment(String commentId) {
        Result result = new Result(500, "删除失败", null);
        if (commentMapper.deleteComment(commentId) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    @Override
    public Result getCommentTree(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        try {
            TableNameEnum relateTableName = TableNameEnum.valueOf(param.get("relateTableName").toString());
            param.put("relateTableName", relateTableName.getValue());
            String id = commentMapper.getCommentId(param);
            String[] ids = id != null ? id.split(",") : null;
            // 基于所有的节点ID查询整条树的路径
            List<CommentInfo> commentList = new ArrayList<>();
            if (ids != null) {
                for (String nodeId : ids) {
                    commentList.addAll(commentMapper.getCommentTree(nodeId));
                    // 去除重复的节点
                    commentList = new ArrayList<>(new LinkedHashSet<>(commentList));
                }
            }
            // 对评论内容进行Base64解码
            List<CommentInfo> commentInfoList = new ArrayList<>();
            for (CommentInfo commentInfo : commentList) {
                String commentContent = commentInfo.getCommentContent();
                try {
                    commentInfo.setCommentContent(new String(Base64.getDecoder().decode(commentContent)));
                } catch (IllegalArgumentException e) {
                    result.setMsg("评论内容解码失败");
                    return result;
                }
                commentInfoList.add(commentInfo);
            }
            // config配置属性字段名和排序等
            TreeNodeConfig config = new TreeNodeConfig();
            config.setIdKey("commentId");
            config.setParentIdKey("commentParentId");
            config.setWeightKey("commentTime");
            config.setNameKey("commentContent");
            List<Tree<Object>> treeNodes = TreeUtil.build(commentInfoList, null, config, ((object, tree) -> {
                tree.putAll(BeanUtil.beanToMap(object));
            }));
            result.setData(treeNodes);
            result.setCode(200);
            result.setMsg("查询成功");
            return result;
        } catch (IllegalArgumentException e) {
            result.setMsg("关联表名错误");
            return result;
        }
    }
}
