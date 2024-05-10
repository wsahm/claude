package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.mom.task.dao.*;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.pojo.entity.*;
import com.sunsheen.mom.task.pojo.enums.FeedbackLevelEnum;
import com.sunsheen.mom.task.pojo.enums.FeedbackSeverityEnum;
import com.sunsheen.mom.task.pojo.enums.FeedbackStateEnum;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.FeedbackService;
import com.sunsheen.mom.task.service.RelateService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackServiceImpl implements FeedbackService {
    @Resource
    private FeedbackMapper feedbackMapper;
    @Resource
    private EpicMapper epicMapper;
    @Resource
    private StoryMapper storyMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private EventMapper eventMapper;
    @Resource
    private RelateMapper relateMapper;
    @Resource
    private RelateService relateService;
    @Resource
    private DasIamApi dasIamApi;

    @Override
    public Result getFeedbackByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        if (param.get("pageNum") != null && param.get("pageSize") != null) {
            int offset = ((int) param.get("pageNum") - 1) * (int) param.get("pageSize");
            param.put("offset", offset);
        }
        List<FeedbackInfo> feedbackInfos = feedbackMapper.getFeedbackByCondition(param);
        result.setData(feedbackInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result insertFeedback(Map<String, Object> param) {
        Result result = new Result(500, "新增失败", null);
        String relatedTableName = (String) param.get("relatedTableName");
        String relatedId = (String) param.get("relatedId");
        param.remove("relatedTableName");
        param.remove("relatedId");
        // 将map转换为实体类
        FeedbackInfo feedbackInfo = JSONObject.toJavaObject(new JSONObject(param), FeedbackInfo.class);
        String id = IdUtil.getSnowflakeNextIdStr();
        feedbackInfo.setFeedbackId(id);
        feedbackInfo.setFeedbackState(0);
        feedbackInfo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        if (relatedTableName != null && relatedId != null) {
            if (feedbackMapper.insertFeedback(feedbackInfo) > 0) {
                Map<String, Object> paramRelate = new HashMap<>();
                paramRelate.put("relateTableName", TableNameEnum.FEEDBACK.toString());
                paramRelate.put("relateDataId", id);
                paramRelate.put("relatedTableName", relatedTableName);
                paramRelate.put("relatedDataId", relatedId);
                paramRelate.put("createAccount", param.get("createAccount"));
                Result relateResult = relateService.addRelate(paramRelate);
                if (relateResult.getCode() != 200) {
                    throw new RuntimeException(relateResult.getMsg());
                }
                // 新增活动信息
                String createAccount = feedbackInfo.getCreateAccount();
                ResponseEntity<String> userEntity = dasIamApi.getUser(createAccount, "");
                if (userEntity.getStatusCode().value() != HttpStatus.OK.value()) {
                    throw new RuntimeException("获取用户信息失败");
                }
                String body = userEntity.getBody();
                JSONObject jsonObject = JSONObject.parseObject(body);
                JSONObject dataObject = jsonObject.getJSONObject("data");
                User createUser = JSONObject.toJavaObject(dataObject, User.class);
                EventInfo eventInfo = new EventInfo();
                eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
                eventInfo.setEventType("新增");
                eventInfo.setOperateAccount(feedbackInfo.getCreateAccount());
                eventInfo.setOperateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                eventInfo.setRelateTableName(TableNameEnum.FEEDBACK.getValue());
                eventInfo.setRelateId(id);
                eventInfo.setEventContent(createUser.getName() + "新增了反馈：" + feedbackInfo.getFeedbackName());
                eventMapper.addEvent(eventInfo);
                result.setCode(200);
                result.setMsg("新增成功");
            }
        } else {
            result.setMsg("关联关系不能为空");
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result updateFeedback(FeedbackInfo feedbackInfo) {
        Result result = new Result(500, "更新失败", null);
        // 新增活动信息
        String updateAccount = feedbackInfo.getUpdateAccount();
        ResponseEntity<String> userEntity = dasIamApi.getUser(updateAccount, "");
        if (userEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户信息失败");
        }
        String body = userEntity.getBody();
        JSONObject jsonObject = JSONObject.parseObject(body);
        JSONObject dataObject = jsonObject.getJSONObject("data");
        User updateUser = JSONObject.toJavaObject(dataObject, User.class);
        String updateName = updateUser.getName();
        List<FeedbackInfo> feedbackList = feedbackMapper.getFeedbackByCondition(Map.of("feedbackId", feedbackInfo.getFeedbackId()));
        FeedbackInfo feedback = feedbackList.get(0);
        EventInfo eventInfo = new EventInfo();
        eventInfo.setEventType("修改");
        eventInfo.setOperateAccount(feedbackInfo.getUpdateAccount());
        eventInfo.setOperateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        eventInfo.setRelateTableName(TableNameEnum.FEEDBACK.getValue());
        eventInfo.setRelateId(feedbackInfo.getFeedbackId());
        if (!feedback.getFeedbackName().equals(feedbackInfo.getFeedbackName())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的名称为：" + feedbackInfo.getFeedbackName());
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getFeedbackDesc().equals(feedbackInfo.getFeedbackDesc())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的描述为：" + feedbackInfo.getFeedbackDesc());
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getFeedbackType().equals(feedbackInfo.getFeedbackType())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的类型为：" + feedbackInfo.getFeedbackType());
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getFeedbackSeverity().equals(feedbackInfo.getFeedbackSeverity())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String feedbackSeverity = FeedbackSeverityEnum.getDescriptionByValue(feedbackInfo.getFeedbackSeverity());
            if (feedbackSeverity == null) {
                throw new RuntimeException("严重程度值不存在，修改失败");
            }
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的严重程度为：" + feedbackSeverity);
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getFeedbackLevel().equals(feedbackInfo.getFeedbackLevel())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String feedbackLevel = FeedbackLevelEnum.getDescriptionByValue(feedbackInfo.getFeedbackLevel());
            if (feedbackLevel == null) {
                throw new RuntimeException("优先级值不存在，修改失败");
            }
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的优先级为：" + feedbackLevel);
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getFeedbackState().equals(feedbackInfo.getFeedbackState())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String feedbackState = FeedbackStateEnum.getDescriptionByValue(feedbackInfo.getFeedbackState());
            if (feedbackState == null) {
                throw new RuntimeException("状态值不存在，修改失败");
            }
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的状态为：" + feedbackState);
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getChargeAccount().equals(feedbackInfo.getChargeAccount())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的负责人为：" + feedbackInfo.getChargeAccount());
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getStartTime().equals(feedbackInfo.getStartTime())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的开始时间为：" + feedbackInfo.getStartTime());
            eventMapper.addEvent(eventInfo);
        }
        if (!feedback.getEndTime().equals(feedbackInfo.getEndTime())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了反馈：" + feedback.getFeedbackName() + " 的结束时间为：" + feedbackInfo.getEndTime());
            eventMapper.addEvent(eventInfo);
        }
        // 更新反馈
        if (feedbackMapper.updateFeedback(feedbackInfo) > 0) {
            result.setCode(200);
            result.setMsg("更新成功");
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result deleteFeedback(String feedbackId) {
        Result result = new Result(500, "删除失败", null);
        if (feedbackMapper.deleteFeedbackById(feedbackId) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    @Override
    public Result getRelateByFeedbackId(String feedbackId) {
        Result result = new Result(500, "查询失败", null);
        Map<String, Object> relatedParam = Map.of("relatedTableName", TableNameEnum.FEEDBACK.getValue(), "relatedDataId", feedbackId);
        List<RelateInfo> relateInfos = relateMapper.getRelated(relatedParam);
        List<EpicInfo> epicInfos = new ArrayList<>();
        List<StoryInfo> storyInfos = new ArrayList<>();
        List<TaskInfo> taskInfos = new ArrayList<>();
        List<FeedbackInfo> feedbackInfos = new ArrayList<>();
        for (RelateInfo relateInfo : relateInfos) {
            if (relateInfo.getRelateTableName().equals(TableNameEnum.EPIC.getValue())) {
                Map<String, Object> relateParam = Map.of("epicId", relateInfo.getRelateDataId());
                epicInfos.addAll(epicMapper.getEpicByCondition(relateParam));
            } else if (relateInfo.getRelateTableName().equals(TableNameEnum.STORY.getValue())) {
                Map<String, Object> relateParam = Map.of("storyId", relateInfo.getRelateDataId());
                storyInfos.addAll(storyMapper.getStoryByCondition(relateParam));
            } else if (relateInfo.getRelateTableName().equals(TableNameEnum.TASK.getValue())) {
                taskInfos.add(taskMapper.getTaskById(relateInfo.getRelateDataId()));
            } else if (relateInfo.getRelateTableName().equals(TableNameEnum.FEEDBACK.getValue())) {
                Map<String, Object> relateParam = Map.of("feedbackId", relateInfo.getRelateDataId());
                feedbackInfos.addAll(feedbackMapper.getFeedbackByCondition(relateParam));
            }
        }
        Map<String, Object> resultData = Map.of("taskInfos", taskInfos, "storyInfos", storyInfos,
                "epicInfos", epicInfos, "feedbackInfos", feedbackInfos);
        result.setData(resultData);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }
}
