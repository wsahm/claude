package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.mom.task.dao.*;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.pojo.entity.*;
import com.sunsheen.mom.task.pojo.enums.EpicStateEnum;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.EpicService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
    @Resource
    private DasIamApi dasIamApi;
    @Resource
    private EventMapper eventMapper;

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

    @Override
    public Result getEpicByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        if (param.containsKey("pageNum") && param.containsKey("pageSize") && param.get("pageNum") != null && param.get("pageSize") != null) {
            int offset = (Integer.parseInt(param.get("pageNum").toString()) - 1) * Integer.parseInt(param.get("pageSize").toString());
            param.put("offset", offset);
        }
        List<EpicInfo> epicInfos = epicMapper.getEpicByCondition(param);
        result.setData(epicInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addEpic(EpicInfo epicInfo) {
        Result result = new Result(500, "新增失败", null);
        String epicId = IdUtil.getSnowflakeNextIdStr();
        epicInfo.setEpicId(epicId);
        epicInfo.setEpicState(0);
        epicInfo.setEpicProgress(0.00);
        epicInfo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        if (epicMapper.addEpic(epicInfo) > 0) {
            // 新增活动信息
            String createAccount = epicInfo.getCreateAccount();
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
            eventInfo.setOperateAccount(epicInfo.getCreateAccount());
            eventInfo.setOperateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            eventInfo.setRelateTableName(TableNameEnum.EPIC.getValue());
            eventInfo.setRelateId(epicId);
            eventInfo.setEventContent(createUser.getName() + "新增了史诗：" + epicInfo.getEpicName());
            eventMapper.addEvent(eventInfo);
            result.setCode(200);
            result.setMsg("新增成功");
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteEpicById(String epicId) {
        Result result = new Result(500, "删除失败", null);
        if (epicMapper.deleteEpicById(epicId) > 0) {
            result.setMsg("删除成功");
            result.setCode(200);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateEpic(EpicInfo epicInfo) {
        Result result = new Result(500, "更新失败", null);
        // 新增活动信息
        String updateAccount = epicInfo.getUpdateAccount();
        ResponseEntity<String> userEntity = dasIamApi.getUser(updateAccount, "");
        if (userEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户信息失败");
        }
        String body = userEntity.getBody();
        JSONObject jsonObject = JSONObject.parseObject(body);
        JSONObject dataObject = jsonObject.getJSONObject("data");
        User updateUser = JSONObject.toJavaObject(dataObject, User.class);
        String updateName = updateUser.getName();
        List<EpicInfo> epicList = epicMapper.getEpicByCondition(Map.of("epicId", epicInfo.getEpicId()));
        EpicInfo epic = epicList.get(0);
        EventInfo eventInfo = new EventInfo();
        eventInfo.setEventType("修改");
        eventInfo.setOperateAccount(epicInfo.getUpdateAccount());
        eventInfo.setOperateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        eventInfo.setRelateTableName(TableNameEnum.EPIC.getValue());
        eventInfo.setRelateId(epicInfo.getEpicId());
        if (!epic.getEpicName().equals(epicInfo.getEpicName())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了史诗：" + epic.getEpicName() + " 的名称为：" + epicInfo.getEpicName());
            eventMapper.addEvent(eventInfo);
        }
        if (!epic.getEpicDesc().equals(epicInfo.getEpicDesc())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了史诗：" + epic.getEpicName() + " 的描述为：" + epicInfo.getEpicDesc());
            eventMapper.addEvent(eventInfo);
        }
        if (!epic.getEpicState().equals(epicInfo.getEpicState())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String epicState = EpicStateEnum.getDescriptionByValue(epicInfo.getEpicState());
            if (epicState == null) {
                throw new RuntimeException("状态值不存在，修改失败");
            }
            eventInfo.setEventContent(updateName + "更新了史诗：" + epic.getEpicName() + " 的状态为：" + epicState);
            eventMapper.addEvent(eventInfo);
        }
        if (!epic.getEpicProgress().equals(epicInfo.getEpicProgress())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "更新了史诗：" + epic.getEpicName() + " 的进度为：" + epicInfo.getEpicProgress() * 100 + "%");
            eventMapper.addEvent(eventInfo);
        }
        if (!epic.getManageAccount().equals(epicInfo.getManageAccount())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            String manageAccount = epicInfo.getManageAccount();
            ResponseEntity<String> userEntity2 = dasIamApi.getUser(manageAccount, "");
            if (userEntity2.getStatusCode().value() != HttpStatus.OK.value()) {
                throw new RuntimeException("获取用户信息失败");
            }
            String body2 = userEntity2.getBody();
            JSONObject jsonObject2 = JSONObject.parseObject(body2);
            JSONObject dataObject2 = jsonObject2.getJSONObject("data");
            User manageUser = JSONObject.toJavaObject(dataObject2, User.class);
            String manageName = manageUser.getName();
            eventInfo.setEventContent(updateName + "更新了史诗：" + epic.getEpicName() + " 的负责人为：" + manageName);
        }
        if (!epic.getStartTime().equals(epicInfo.getStartTime())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了史诗：" + epic.getEpicName() + " 的开始时间为：" + epicInfo.getStartTime());
            eventMapper.addEvent(eventInfo);
        }
        if (!epic.getEndTime().equals(epicInfo.getEndTime())) {
            eventInfo.setEventId(IdUtil.getSnowflakeNextIdStr());
            eventInfo.setEventContent(updateName + "修改了史诗：" + epic.getEpicName() + " 的结束时间为：" + epicInfo.getEndTime());
            eventMapper.addEvent(eventInfo);
        }
        // 更新史诗
        if (epicMapper.updateEpic(epicInfo) > 0) {
            result.setMsg("更新成功");
            result.setCode(200);
        }
        return result;
    }

    @Override
    public Result getPreEpicInfo(String epicId) {
        Result result = new Result(500, "查询失败", null);
        List<String> preEpicIdList = epicMapper.getPreEpicId(epicId);
        List<EpicInfo> epicInfos = new ArrayList<>();
        for (String preEpicId : preEpicIdList) {
            epicInfos.addAll(epicMapper.getEpicByCondition(Map.of("epicId", preEpicId)));
        }
        result.setData(epicInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }
}
