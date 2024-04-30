package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.sunsheen.mom.task.dao.FeedbackMapper;
import com.sunsheen.mom.task.pojo.entity.FeedbackInfo;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.FeedbackService;
import com.sunsheen.mom.task.service.RelateService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackServiceImpl implements FeedbackService {
    @Resource
    private FeedbackMapper feedbackMapper;
    @Resource
    private RelateService relateService;

    @Override
    public Result getFeedbackByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        if (param.get("pageNum") != null && param.get("pageSize") != null) {
            int offset = ((Integer) param.get("pageNum") - 1) * ((Integer) param.get("pageSize"));
            param.put("offset", offset);
        }
        List<FeedbackInfo> feedbackInfos = feedbackMapper.getFeedbackByCondition(param);
        result.setData(feedbackInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    @Override
    public Result insertFeedback(Map<String, Object> param) {
        Result result = new Result(500, "新增失败", null);
        String relatedTableName = (String) param.get("relatedTableName");
        String relatedId = (String) param.get("relatedId");
        param.remove("relatedTableName");
        param.remove("relatedId");
        // 将map转换为实体类
        FeedbackInfo feedbackInfo = new FeedbackInfo();
        BeanUtils.copyProperties(param, feedbackInfo);
        String id = IdUtil.getSnowflakeNextIdStr();
        feedbackInfo.setFeedbackId(id);
        feedbackInfo.setFeedbackState(0);
        feedbackInfo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        if (feedbackMapper.insertFeedback(feedbackInfo) > 0) {
            if (relatedTableName != null && relatedId != null) {
                Map<String, Object> paramRelate = new HashMap<>();
                paramRelate.put("relateTableName", TableNameEnum.FEEDBACK);
                paramRelate.put("relateDataId", id);
                paramRelate.put("relatedTableName", relatedTableName);
                paramRelate.put("relatedDataId", relatedId);
                Result relateResult = relateService.addRelate(paramRelate);
                if (relateResult.getCode() != 200) {
                    result.setMsg("反馈新增成功，但关联关系新增失败，原因：" + relateResult.getMsg());
                    return result;
                }
            }
            result.setCode(200);
            result.setMsg("新增成功");
        }
        return result;
    }
}
