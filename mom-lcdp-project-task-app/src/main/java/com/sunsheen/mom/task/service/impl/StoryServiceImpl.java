package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.mom.task.dao.*;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.pojo.entity.*;
import com.sunsheen.mom.task.pojo.enums.StoryLevelEnum;
import com.sunsheen.mom.task.pojo.enums.StoryStateEnum;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.EpicService;
import com.sunsheen.mom.task.service.StoryService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StoryServiceImpl implements StoryService {
    @Resource
    private StoryMapper storyMapper;
    @Resource
    private EpicMapper epicMapper;
    @Resource
    private RelateMapper relateMapper;
    @Resource
    private FeedbackMapper feedbackMapper;
    @Resource
    private FileMapper fileMapper;
    @Resource
    private EventMapper eventMapper;
    @Resource
    private DasIamApi dasIamApi;
    @Resource
    private EpicService epicService;

    @Override
    public Result getEpicAndStoryByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        List<Map<String, Object>> mapList = new ArrayList<>();
        if (param.containsKey("storyName") && param.get("storyName") != null && !"".equals(param.get("storyName"))) {
            List<StoryInfo> storyInfos = storyMapper.getStoryByCondition(param);
            List<String> epicIdList = new ArrayList<>();
            for (StoryInfo storyInfo : storyInfos) {
                String epicId = storyInfo.getEpicId();
                if (!epicIdList.contains(epicId)) {
                    epicIdList.add(epicId);
                    List<EpicInfo> epicInfo1 = epicMapper.getEpicByCondition(Map.of("epicId", epicId));
                    EpicInfo epicInfo = epicInfo1.get(0);
                    Map<String, Object> epicMap = getEpicMap(epicInfo);
                    if (epicMap == null) {
                        result.setMsg("数据转换失败");
                        return result;
                    }
                    // 获取故事
                    List<StoryInfo> storyList = storyMapper.getStoryByCondition(Map.of("epicId", epicMap.get("epicId").toString(),
                            "storyName", param.get("storyName")));
                    epicMap.put("story", storyList);
                    epicMap.put("storyCount", storyList.size());
                    mapList.add(epicMap);
                }
            }
        } else {
            List<EpicInfo> epicInfos = epicMapper.getEpicByCondition(param);
            for (EpicInfo epicInfo : epicInfos) {
                Map<String, Object> epicMap = getEpicMap(epicInfo);
                if (epicMap == null) {
                    result.setMsg("数据转换失败");
                    return result;
                }
                // 获取故事
                List<StoryInfo> storyList = storyMapper.getStoryByCondition(Map.of("epicId", epicMap.get("epicId").toString()));
                epicMap.put("story", storyList);
                epicMap.put("storyCount", storyList.size());
                mapList.add(epicMap);
            }
        }
        result.setData(mapList);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    private Map<String, Object> getEpicMap(EpicInfo epicInfo) {
        Map<String, Object> epicMap = new HashMap<>();
        // 实体转换为Map
        Class<?> clazz = epicInfo.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            String fieldName = field.getName();
            try {
                Object fieldValue = field.get(epicInfo);
                epicMap.put(fieldName, fieldValue);
            } catch (IllegalAccessException e) {
                return null;
            }
        }
        // 根据account获取name、avatar
        String manageAccount = epicMap.get("manageAccount").toString();
        ResponseEntity<String> userEntity = dasIamApi.getUser(manageAccount, "");
        if (userEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户信息失败");
        }
        String body = userEntity.getBody();
        JSONObject jsonObject = JSONObject.parseObject(body);
        JSONObject dataObject = jsonObject.getJSONObject("data");
        User manageUser = JSONObject.toJavaObject(dataObject, User.class);
        epicMap.put("managerName", manageUser.getName());
        epicMap.put("managerPic", manageUser.getAvatar());
        epicMap.remove("manageAccount");
        // 获取附件
        List<FileInfo> appendix = fileMapper.getFileByEpicId(epicMap.get("epicId").toString());
        epicMap.put("appendix", appendix);
        // 获取关联关系
        Map<String, Object> relateMap = (Map<String, Object>) epicService.getRelateByEpicId(epicMap.get("epicId").toString()).getData();
        epicMap.put("relation", relateMap);
        return epicMap;
    }

    @Override
    public Result getStoryByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        List<StoryInfo> storyInfos = storyMapper.getStoryByCondition(param);
        result.setData(storyInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    @Override
    public Result getRelateByStoryId(String storyId) {
        Result result = new Result(500, "查询失败", null);
        Map<String, Object> storyParam = Map.of("storyId", storyId);
        List<StoryInfo> storyInfo = storyMapper.getStoryByCondition(storyParam);
        String epicId = storyInfo.get(0).getEpicId();
        Map<String, Object> epicParam = Map.of("epicId", epicId);
        List<EpicInfo> epicInfos = epicMapper.getEpicByCondition(epicParam);
        Map<String, Object> relateParam = Map.of("relateTableName", TableNameEnum.STORY.getValue(), "relateDataId", storyId);
        List<RelateInfo> relateInfos = relateMapper.getRelate(relateParam);
        List<StoryInfo> storyInfos = new ArrayList<>();
        List<FeedbackInfo> feedbackInfos = new ArrayList<>();
        for (RelateInfo relateInfo : relateInfos) {
            if (relateInfo.getRelatedTableName().equals(TableNameEnum.STORY.getValue())) {
                Map<String, Object> relatedParam = Map.of("storyId", relateInfo.getRelatedDataId());
                storyInfos.addAll(storyMapper.getStoryByCondition(relatedParam));
            } else if (relateInfo.getRelatedTableName().equals(TableNameEnum.FEEDBACK.getValue())) {
                Map<String, Object> relatedParam = Map.of("feedbackId", relateInfo.getRelatedDataId());
                feedbackInfos.addAll(feedbackMapper.getFeedbackByCondition(relatedParam));
            }
        }
        Map<String, Object> resultData = Map.of("storyInfos", storyInfos, "epicInfos", epicInfos, "feedbackInfos", feedbackInfos);
        result.setData(resultData);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    @Override
    public Result getTaskByStoryId(String storyId) {
        Result result = new Result(500, "查询失败", null);
        List<TaskInfo> taskInfos = storyMapper.getTaskByStoryId(storyId);
        result.setData(taskInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result addStory(StoryInfo storyInfo) {
        Result result = new Result(500, "新增失败", null);
        // 新增故事
        String storyId = IdUtil.getSnowflakeNextIdStr();
        storyInfo.setStoryId(storyId);
        storyInfo.setStoryState(0);
        storyInfo.setStoryProgress(0.00);
        storyInfo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        if (storyMapper.insertStory(storyInfo) > 0) {
            // 新增活动信息
            String createAccount = storyInfo.getCreateAccount();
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
            eventInfo.setOperateAccount(storyInfo.getCreateAccount());
            eventInfo.setOperateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            eventInfo.setRelateTableName(TableNameEnum.STORY.getValue());
            eventInfo.setRelateId(storyId);
            eventInfo.setEventContent(createUser.getName() + "新增了故事:" + storyInfo.getStoryName());
            eventMapper.addEvent(eventInfo);
            result.setCode(200);
            result.setMsg("新增成功");
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result updateStory(StoryInfo storyInfo) {
        Result result = new Result(500, "更新失败", null);
        // 新增活动信息
        String updateAccount = storyInfo.getUpdateAccount();
        ResponseEntity<String> userEntity = dasIamApi.getUser(updateAccount, "");
        if (userEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户信息失败");
        }
        String body = userEntity.getBody();
        JSONObject jsonObject = JSONObject.parseObject(body);
        JSONObject dataObject = jsonObject.getJSONObject("data");
        User updateUser = JSONObject.toJavaObject(dataObject, User.class);
        String updateName = updateUser.getName();
        List<StoryInfo> storyList = storyMapper.getStoryByCondition(Map.of("storyId", storyInfo.getStoryId()));
        StoryInfo story = storyList.get(0);
        EventInfo eventInfo = new EventInfo();
        eventInfo.setEventType("修改");
        eventInfo.setOperateAccount(storyInfo.getUpdateAccount());
        eventInfo.setOperateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        eventInfo.setRelateTableName(TableNameEnum.STORY.getValue());
        eventInfo.setRelateId(storyInfo.getStoryId());
        if (!story.getStoryName().equals(storyInfo.getStoryName())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的名称为：" + storyInfo.getStoryName());
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getStoryDesc().equals(storyInfo.getStoryDesc())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的描述为：" + storyInfo.getStoryDesc());
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getStoryType().equals(storyInfo.getStoryType())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的类型为：" + storyInfo.getStoryType());
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getStoryLevel().equals(storyInfo.getStoryLevel())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String storyLevel = StoryLevelEnum.getDescriptionByValue(storyInfo.getStoryLevel());
            if (storyLevel == null) {
                throw new RuntimeException("优先级值不存在，修改失败");
            }
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的优先级为：" + storyLevel);
            eventMapper.addEvent(eventInfo);
        }
        if ((story.getStoryPoint() == null && storyInfo.getStoryPoint() != null)
                || (story.getStoryPoint() != null && !story.getStoryPoint().equals(storyInfo.getStoryPoint()))) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的故事点为：" + storyInfo.getStoryPoint());
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getStoryState().equals(storyInfo.getStoryState())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String storyState = StoryStateEnum.getDescriptionByValue(storyInfo.getStoryState());
            if (storyState == null) {
                throw new RuntimeException("状态值不存在，修改失败");
            }
            eventInfo.setEventContent(updateName + "更新了故事：" + story.getStoryName() + " 的状态为：" + storyState);
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getStoryProgress().equals(storyInfo.getStoryProgress())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "更新了故事：" + story.getStoryName() + " 的进度为：" + storyInfo.getStoryProgress() * 100 + "%");
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getChargeAccount().equals(storyInfo.getChargeAccount())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String chargeAccount = storyInfo.getChargeAccount();
            ResponseEntity<String> userEntity2 = dasIamApi.getUser(chargeAccount, "");
            if (userEntity2.getStatusCode().value() != HttpStatus.OK.value()) {
                throw new RuntimeException("获取用户信息失败");
            }
            String body2 = userEntity2.getBody();
            JSONObject jsonObject2 = JSONObject.parseObject(body2);
            JSONObject dataObject2 = jsonObject2.getJSONObject("data");
            User chargeUser = JSONObject.toJavaObject(dataObject2, User.class);
            String chargeName = chargeUser.getName();
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的负责人为：" + chargeName);
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getStartTime().equals(storyInfo.getStartTime())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的开始时间为：" + storyInfo.getStartTime());
            eventMapper.addEvent(eventInfo);
        }
        if (!story.getEndTime().equals(storyInfo.getEndTime())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了故事：" + story.getStoryName() + " 的结束时间为：" + storyInfo.getEndTime());
            eventMapper.addEvent(eventInfo);
        }
        // 更新故事
        if (storyMapper.updateStory(storyInfo) > 0) {
            result.setCode(200);
            result.setMsg("更新成功");
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result deleteStory(String storyId) {
        Result result = new Result(500, "删除失败", null);
        if (storyMapper.deleteStory(storyId) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    @Override
    public Result getPreStoryInfo(String storyId) {
        Result result = new Result(500, "查询失败", null);
        List<String> preStoryIdList = storyMapper.getPreStoryId(storyId);
        List<StoryInfo> storyInfos = new ArrayList<>();
        for (String preStoryId : preStoryIdList) {
            storyInfos.addAll(storyMapper.getStoryByCondition(Map.of("storyId", preStoryId)));
        }
        result.setData(storyInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }
}
