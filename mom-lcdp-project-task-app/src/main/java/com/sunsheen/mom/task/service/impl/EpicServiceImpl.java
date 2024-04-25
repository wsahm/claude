package com.sunsheen.mom.task.service.impl;

import com.sunsheen.mom.task.dao.EpicMapper;
import com.sunsheen.mom.task.dao.FeedbackMapper;
import com.sunsheen.mom.task.dao.ProjectMapper;
import com.sunsheen.mom.task.dao.RelateMapper;
import com.sunsheen.mom.task.pojo.entity.*;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.EpicService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EpicServiceImpl implements EpicService {
    @Resource
    private EpicMapper epicMapper;
    @Resource
    private ProjectMapper projectMapper;
    @Resource
    private RelateMapper relateMapper;
    @Resource
    private FeedbackMapper feedbackMapper;

    @Override
    public Result getRelateByEpicId(String epicId) {
        Result result = new Result(500, "查询失败", null);
        List<EpicInfo> epicInfo = epicMapper.getEpicByCondition(Map.of("epicId", epicId));
        String projectId = epicInfo.get(0).getProjectId();
        List<ProjectInfo> projectInfos = projectMapper.getProjectByCondition(Map.of("projectId", projectId));
        Map<String, Object> relateParam = Map.of("relateTableName", TableNameEnum.EPIC.getValue(), "relateDataId", epicId);
        List<RelateInfo> relateInfos = relateMapper.getRelate(relateParam);
        List<EpicInfo> epicInfos = new ArrayList<>();
        List<FeedbackInfo> feedbackInfos = new ArrayList<>();
        for (RelateInfo relateInfo : relateInfos) {
            if (relateInfo.getRelatedTableName().equals(TableNameEnum.EPIC.getValue())) {
                Map<String, Object> relatedParam = Map.of("epicId", relateInfo.getRelatedDataId());
                epicInfos.addAll(epicMapper.getEpicByCondition(relatedParam));
            } else if (relateInfo.getRelatedTableName().equals(TableNameEnum.FEEDBACK.getValue())) {
                Map<String, Object> relatedParam = Map.of("feedbackId", relateInfo.getRelatedDataId());
                feedbackInfos.addAll(feedbackMapper.getFeedbackByCondition(relatedParam));
            }
        }
        Map<String, Object> resultData = Map.of("epicInfos", epicInfos, "projectInfos", projectInfos, "feedbackInfos", feedbackInfos);
        result.setData(resultData);
        result.setCode(200);
        return result;
    }

}
