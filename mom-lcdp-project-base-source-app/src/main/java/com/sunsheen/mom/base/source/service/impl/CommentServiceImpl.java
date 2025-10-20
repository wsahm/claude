package com.sunsheen.mom.base.source.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.hutool.core.net.Ipv4Util;

import com.sunsheen.jfids.das.spring.common.pojo.dto.iam.Account;
import com.sunsheen.jfids.das.spring.common.utils.DateUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.repository.CommentRepository;
import com.sunsheen.mom.base.source.service.CommentService;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.pojo.entity.Comment;
import com.sunsheen.mom.base.source.utils.TokenUtil;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class CommentServiceImpl implements CommentService {
	@Resource
	private CommentRepository commentRepository;
	@Resource
	private IamService iamService;

	@Override
	public Restful getCommentByLibIdAndType(String libId, String libType) {
		List<Comment> commentList = commentRepository.findByLibIdAndLibType(libId, libType);
		List<JSONObject> commentJsonList = new ArrayList<>();
		for (Comment comment : commentList) {
			if (StrUtil.isBlank(comment.getCreatedBy())) {
				commentJsonList.add((JSONObject) JSON.toJSON(comment));
				continue;
			}
			IamAccountDto user = iamService.getUserById(comment.getCreatedBy());
			JSONObject commentJson = (JSONObject) JSON.toJSON(comment);
			commentJson.put("createdByInfo", user);
			commentJsonList.add(commentJson);
		}
		return Restful.ok("查询成功", commentJsonList);
	}

	@Override
	public Restful insertComment(Comment comment, HttpServletRequest request) {
        if (StrUtil.isBlank(comment.getCommContent())) {
            return Restful.error("评论不能为空");
        }
        if (comment.getCommContent().length() > 500) {
            return Restful.error("评论不能超过500字");
        }
		Account account = TokenUtil.getTokenUser();
		if (CharSequenceUtil.isEmpty(comment.getLibId()) || CharSequenceUtil.isEmpty(comment.getCommContent())
				|| CharSequenceUtil.isEmpty(comment.getLibType())) {
			return Restful.error("参数需要包含libId、libType与commContent且不能为空");
		}
		comment.setCommId(IdUtil.getSnowflakeNextIdStr());
		comment.setCreatedBy(account.getId());
		comment.setCreationIp(request.getRemoteAddr());
		comment.setCreationDate(DateUtil.formatDateTime(new Date()));
		commentRepository.save(comment);
		return Restful.ok("评论成功");
	}
}
