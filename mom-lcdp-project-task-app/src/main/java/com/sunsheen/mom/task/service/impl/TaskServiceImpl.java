package com.sunsheen.mom.task.service.impl;

import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.constants.Constants;
import com.sunsheen.mom.task.dao.*;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.pojo.*;
import com.sunsheen.mom.task.pojo.entity.*;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.pojo.enums.TaskStateEnum;
import com.sunsheen.mom.task.pojo.enums.TaskTagEnum;
import com.sunsheen.mom.task.pojo.vo.TaskActivityVO;
import com.sunsheen.mom.task.pojo.vo.TaskUpdateVO;
import com.sunsheen.mom.task.pojo.vo.TaskVO;
import com.sunsheen.mom.task.service.MessageService;
import com.sunsheen.mom.task.utils.Result;
import com.sunsheen.mom.task.utils.TaskBoardUtil;
import com.sunsheen.mom.task.utils.TreeUtils;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunsheen.jfids.das.spring.iam.client.model.Role;
import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.mom.task.service.TaskService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;

@Service
public class TaskServiceImpl implements TaskService {
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private StoryMapper storyMapper;
    @Resource
    private EpicMapper epicMapper;
    @Resource
    private RelateMapper relateMapper;
    @Resource
    private FeedbackMapper feedbackMapper;
    @Resource
    private TaskActivityMapper taskActivityMapper;
    @Resource
    private DasIamApi dasIamApi;
    @Resource
    private MessageService messageService;

    // 查询任务流程图
    @Override
    public Result getTaskFlowChart(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        List<TaskNode> taskNodes = taskMapper.getTaskNodesByCondition(param);
        List<TaskEdge> taskEdges = taskMapper.getTaskEdgesByCondition(param);
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("data", taskNodes);
        Map<String, Object> linksMap = new HashMap<>();
        linksMap.put("links", taskEdges);
        dataMap.put("collections", linksMap);
        result.setData(dataMap);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    // 获取任务状态统计
    @Override
    public Result getTaskStateCount(String projectId) {
        Result result = new Result(500, "查询失败", null);
        List<Map<String, Object>> taskStateCount = taskMapper.getTaskStateCount(projectId);
        long stateCountAll = 0;
        for (Map<String, Object> map : taskStateCount) {
            long stateCount = (long) map.get("state_count");
            stateCountAll += stateCount;
        }
        Map<String, Object> taskStateCountMap = new HashMap<>();
        taskStateCountMap.put("stateCountAll", stateCountAll);
        taskStateCountMap.put("taskStateCount", taskStateCount);
        result.setData(taskStateCountMap);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    // 获取项目进度
    @Override
    public Result getProjectProgress(String projectId) {
        Result result = new Result(500, "查询失败", null);
        ProjectInfo projectInfo = taskMapper.getProjectInfoByProjectId(projectId);
        String startTime = projectInfo.getPlanStarttime();
        String endTime = projectInfo.getPlanEndtime();
        LocalDate start = LocalDate.parse(startTime);
        LocalDate end = LocalDate.parse(endTime);
        long daysAll = end.toEpochDay() - start.toEpochDay();
        long daysNow = LocalDate.now().toEpochDay() - start.toEpochDay();
        Double planProgress1 = (double) daysNow / (double) daysAll;
        DecimalFormat df = new DecimalFormat("#.##");
        String planProgress = df.format(planProgress1);
        Double realProgress1 = projectInfo.getProjectProgress();
        String realProgress = df.format(realProgress1);
        Map<String, Object> projectProgress = new HashMap<>();
        projectProgress.put("realProgress", realProgress);
        projectProgress.put("planProgress", planProgress);
        result.setData(projectProgress);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    // 根据任务ID查询任务
    @Override
    public Result getTaskByTaskId(String taskId) {
        Result result = new Result(500, "查询失败", null);
        TaskInfo taskInfo = taskMapper.getTaskById(taskId);
        result.setData(taskInfo);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    // 给前置节点标记错误
    @Override
    public Result setPreNodeError(Map<String, Object> param) {
        Result result = new Result(500, "标记失败", null);
        String type;
        String name;
        String manager;
        if (param.get("type").equals("task")) {
            type = "任务";
            name = taskMapper.getTaskById(param.get("preNodeId").toString()).getTaskTitle();
            manager = taskMapper.getTaskById(param.get("preNodeId").toString()).getTaskAssignerId();
            param.put("type", "portal_task_info");
        } else if (param.get("type").equals("story")) {
            type = "故事";
            name = storyMapper.getStoryByCondition(Map.of("storyId", param.get("preNodeId").toString())).getFirst().getStoryName();
            manager = storyMapper.getStoryByCondition(Map.of("storyId", param.get("preNodeId").toString())).getFirst().getChargeAccount();
            param.put("type", "portal_story_info");
        } else if (param.get("type").equals("epic")) {
            type = "史诗";
            name = epicMapper.getEpicByCondition(Map.of("epicId", param.get("preNodeId").toString())).getFirst().getEpicName();
            manager = epicMapper.getEpicByCondition(Map.of("epicId", param.get("preNodeId").toString())).getFirst().getManageAccount();
            param.put("type", "portal_epic_info");
        } else {
            result.setMsg("节点类型错误");
            return result;
        }
        if (taskMapper.setPreNodeError(param) > 0) {
            String message = "您的" + type + "：" + name + " 已被标记为错误，请及时处理。";
            messageService.sendMessage(manager, message);
            result.setCode(200);
            result.setMsg("标记成功");
        }
        return result;
    }

    // 给前置节点标记正常
    @Override
    public Result setPreNodeNormal(Map<String, Object> param) {
        Result result = new Result(500, "标记失败", null);
        if (param.get("type").equals("task")) {
            param.put("type", "portal_task_info");
        } else if (param.get("type").equals("story")) {
            param.put("type", "portal_story_info");
        } else if (param.get("type").equals("epic")) {
            param.put("type", "portal_epic_info");
        } else {
            result.setMsg("节点类型错误");
            return result;
        }
        if (taskMapper.setPreNodeNormal(param) > 0) {
            result.setCode(200);
            result.setMsg("标记成功");
        }
        return result;
    }

    // 获取前置任务信息
    @Override
    public Result getPreTaskInfo(String taskId) {
        Result result = new Result(500, "查询失败", null);
        List<String> preTaskIdList = taskMapper.getPreTaskId(taskId);
        List<TaskInfo> taskInfos = new ArrayList<>();
        for (String preTaskId : preTaskIdList) {
            taskInfos.add(taskMapper.getTaskById(preTaskId));
        }
        result.setData(taskInfos);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    // 获取任务关联关系
    @Override
    public Result getRelateByTaskId(String taskId) {
        Result result = new Result(500, "查询失败", null);
        TaskInfo taskInfo = taskMapper.getTaskById(taskId);
        List<StoryInfo> storyInfos = new ArrayList<>();
        List<TaskInfo> taskInfos = new ArrayList<>();
        List<FeedbackInfo> feedbackInfos = new ArrayList<>();
        String storyId = taskInfo.getStoryId();
        if (storyId != null) {
            Map<String, Object> storyIdMap = Map.of("storyId", storyId);
            storyInfos.addAll(storyMapper.getStoryByCondition(storyIdMap));
        } else {
            String taskParentId = taskInfo.getTaskParentId();
            taskInfos.add(taskMapper.getTaskById(taskParentId));
        }
        Map<String, Object> relateParam = Map.of("relateTableName", TableNameEnum.TASK.getValue(), "relateDataId", taskId);
        List<RelateInfo> relateInfos = relateMapper.getRelate(relateParam);
        for (RelateInfo relateInfo : relateInfos) {
            if (relateInfo.getRelatedTableName().equals(TableNameEnum.TASK.getValue())) {
                taskInfos.add(taskMapper.getTaskById(relateInfo.getRelatedDataId()));
            } else if (relateInfo.getRelatedTableName().equals(TableNameEnum.FEEDBACK.getValue())) {
                Map<String, Object> relatedParam = Map.of("feedbackId", relateInfo.getRelatedDataId());
                feedbackInfos.addAll(feedbackMapper.getFeedbackByCondition(relatedParam));
            }
        }
        Map<String, Object> resultMap = Map.of("storyInfos", storyInfos, "taskInfos", taskInfos, "feedbackInfos", feedbackInfos);
        result.setData(resultMap);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    @Override
    public List<TreeData> getTaskMenu() {
        // 查询菜单所有信息
        List<TreeData> treeDates = taskMapper.selectPortalMenu();
        List<TreeData> treeList = TreeUtils.findTree(treeDates);
        for (TreeData data : treeList) {
            if (CollUtil.isNotEmpty(data.getChildren())) {
                data.setCheckbox(data.getChildren().size() + "");
            } else {
                data.setCheckbox(0 + "");
            }
        }

        return treeList;
    }

    @Override
    public List<PortalTaskCode> getTaskType() {
        return taskMapper.selectTaskType();
    }

    @Override
    public Restful<PortalTaskInfo> getTaskById(String taskId) {
        return Restful.<PortalTaskInfo>builder().code(Restful.CODE_OK).data(taskMapper.selectById(taskId))
                .build();
    }

    /**
     * 任务类型加上,页面初始加载，与点击任务状态
     */
    @Override
    public Map<String, Object> getTaskByExecId(Integer taskState, String taskTypeId, String taskExecId, Integer tag,
                                               String projectId, String taskTitle, Integer pageNum, Integer pageSize) {
        if (CharSequenceUtil.isBlank(taskExecId)) {
            return new HashMap<>(16);
        }
        Integer offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> countInfo = new ArrayList<>();
        List<PortalTaskInfo> taskList = new ArrayList<>();
        Map<String, Object> result = new HashMap<>(TaskBoardUtil.getMapInitCapacity(2));
        // 查看所有任务类型--页面初始加载时，展示该用户所有任务数据（只分为我的待办与查看所有）
        // 此时，任务状态随便传一个值即可， 查看所有任务状态
        if (Constants.ALL.equals(taskTypeId)) {
            List<String> taskTypeList = taskMapper.getTaskTypeIdList();
            int state = taskState;
            // 获取任务状态
            Integer[] stateList = TaskBoardUtil.getTaskStateArray();
            // 遍历任务状态
            for (int i = 0; i < stateList.length; i++) {
                // 遍历任务类型
                for (String taskType : taskTypeList) {
//                    List<PortalTaskInfo> data = getTaskListByCondition(stateList[i], taskType, taskExecId, tag,
//                            projectId, taskTitle);
//                    taskList.addAll(data);
                    if (state == stateList[i]) {
                        Map<String, Object> item = getTaskCount(taskState, taskType, taskExecId, tag, projectId);
                        countInfo.add(item);
                    }
                }
            }
            taskList = getTaskListByCondition(null, null, taskExecId, tag, projectId, taskTitle, offset, pageSize);
            int total = getTaskListByCondition(null, null, taskExecId, tag, projectId, taskTitle, null, null).size();
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("taskList", taskList);
            taskMap.put("total", total);
            result.put("countInfo", countInfo);
            result.put("taskInfo", taskMap);

            return result;
        }

        // 获取任务大类id列表
        List<String> taskTypeList = taskMapper.getTaskTypeIdList();

        for (String id : taskTypeList) {
            Map<String, Object> item = getTaskCount(taskState, id, taskExecId, tag, projectId);
            if (CollUtil.isNotEmpty(item)) {
                countInfo.add(item);
            }
        }
        // 获取任务类型、状态等对应的数据
        // @SS为满足3/22所提需求(异常状态数据也显示在未开始状态下)，将异常与未开始放一起
        int total;
        if (taskState.intValue() == TaskStateEnum.recevied.getCode()) {
            taskList = getTaskListByCondition(-1, taskTypeId, taskExecId, tag, projectId, taskTitle, offset, pageSize);
            total = getTaskListByCondition(-1, taskTypeId, taskExecId, tag, projectId, taskTitle, null, null).size();
        } else {
            taskList = getTaskListByCondition(taskState, taskTypeId, taskExecId, tag, projectId, taskTitle, offset, pageSize);
            total = getTaskListByCondition(taskState, taskTypeId, taskExecId, tag, projectId, taskTitle, null, null).size();
        }
        // end

        Map<String, Object> taskMap = new HashMap<>();
        taskMap.put("taskList", taskList);
        taskMap.put("total", total);
        result.put("countInfo", countInfo);
        result.put("taskInfo", taskMap);

        return result;
    }

    /**
     * 根据任务类型、执行人、项目查看任务,不区分任务状态
     */
    @Override
    public Map<String, Object> getTaskByTaskType(Integer tag, String taskTypeId, String taskExecId, String projectId,
                                                 String taskTitle, Integer pageNum, Integer pageSize) {
        List<Map<String, Object>> countInfo = new ArrayList<>();
        List<PortalTaskInfo> taskList = new ArrayList<>();
        Map<String, Object> result = new HashMap<>(TaskBoardUtil.getMapInitCapacity(2));
        List<String> taskTypeList = taskMapper.getTaskTypeIdList();
        if (CharSequenceUtil.isEmpty(projectId)) {
            projectId = "";
        }
        // 遍历主类型id，组装类型与其状态数量
        for (String taskType : taskTypeList) {
            // 只是为了统计数量，任务状态可以随便传
            Map<String, Object> item = getTaskCount(TaskStateEnum.recevied.getCode(), taskType, taskExecId, tag,
                    projectId);
            countInfo.add(item);
        }
//        Integer[] stateList = TaskBoardUtil.getTaskStateArray();
        // 遍历任务状态
//        for (int i = 0; i < stateList.length; i++) {
//            // 数据
//            List<PortalTaskInfo> data = getTaskListByCondition(stateList[i], taskTypeId, taskExecId, tag, projectId, taskTitle);
//            taskList.addAll(data);
//        }
        int offset = (pageNum - 1) * pageSize;
        taskList = getTaskListByCondition(null, taskTypeId, taskExecId, tag, projectId, taskTitle, offset, pageSize);
        int total = getTaskListByCondition(null, taskTypeId, taskExecId, tag, projectId, taskTitle, null, null).size();
        Map<String, Object> taskMap = new HashMap<>();
        taskMap.put("taskList", taskList);
        taskMap.put("total", total);
        result.put("countInfo", countInfo);
        result.put("taskInfo", taskMap);

        return result;
    }

    /**
     * 此方法用户获取任务列表及任务类型各对应数量
     *
     * @param taskState  任务状态
     * @param taskTypeId 任务类型id
     * @param taskExecId 执行人id
     * @param tag        查看所有或我的待办
     * @param projectId  项目id
     * @param taskTitle  任务标题
     * @return
     */
    private List<PortalTaskInfo> getTaskListByCondition(Integer taskState, String taskTypeId, String taskExecId,
                                                        Integer tag, String projectId, String taskTitle, Integer offset, Integer pageSize) {
        List<PortalTaskInfo> taskList = new ArrayList<>();
        if (CharSequenceUtil.isBlank(taskExecId)) {
            return taskList;
        }
        if (Constants.PROJECT_ALL.equals(projectId)) {
            projectId = "";
        }
        // 获取子类型列表
        List<String> childList = getChildrenId(taskTypeId);
        // 我的待办
        if (tag == TaskTagEnum.MYSELF.getCode()) {
            QueryWrapper<PortalTaskInfo> queryWrapper = new QueryWrapper<>();
            if (taskState != null) {
                if (taskState != -1) {
                    queryWrapper.eq("task_state", taskState);
                } else {
                    queryWrapper.nested(wrapper -> wrapper.eq("task_state", TaskStateEnum.recevied.getCode())
                            .or()
                            .eq("task_state", TaskStateEnum.error.getCode()));
                }
            }
            if (CharSequenceUtil.isNotEmpty(projectId)) {
                queryWrapper.eq("project_id", projectId);
            }
            if (!"all".equals(taskExecId)) {
                queryWrapper.eq("task_exec_id", taskExecId);
            }
            // 增加in条件
            if (childList != null && !childList.isEmpty()) {
                queryWrapper.in("task_type_id", childList);
            }
            queryWrapper.like("task_title", taskTitle);
            if (offset != null && pageSize != null) {
                queryWrapper.last("limit " + offset + "," + pageSize);
            }
            taskList = taskMapper.selectList(queryWrapper);
        } else { // 查看所有
            Map<String, Object> hashMap = new HashMap<>();
            hashMap.put("taskState", taskState == null ? "" : taskState);
            hashMap.put("taskExecId", taskExecId.equals("all") ? "" : taskExecId);
            // 类型下所有子类型
            hashMap.put("children", childList);
            hashMap.put("projectId", projectId);
            hashMap.put("taskTitle", taskTitle);
            hashMap.put("offset", offset);
            hashMap.put("pageSize", pageSize);
            taskList = taskMapper.selectTask(hashMap);
        }
        // 设置用户信息
        for (PortalTaskInfo portalTaskInfo : taskList) {
            //
            String userId = portalTaskInfo.getTaskExecId();
            if (CharSequenceUtil.isNotEmpty(userId)) {
                ResponseEntity<String> responseEntity = dasIamApi.getUser(userId, "");
                if (responseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
                    continue;
                }
                String body = responseEntity.getBody();
                JSONObject jsonObject = JSONObject.parseObject(body);
                JSONObject dataObject = jsonObject.getJSONObject("data");
                User user = JSONObject.toJavaObject(dataObject, User.class);
                portalTaskInfo.setNickname(user.getName());
                String avatarUrl = user.getAvatar();
                if (CharSequenceUtil.isNotEmpty(avatarUrl)) {
                    portalTaskInfo.setAvatar(avatarUrl);
                }
            }
            String typeName = taskMapper.selectTaskTypeById(portalTaskInfo.getTaskTypeId());
            portalTaskInfo.setTaskTypeName(typeName);
        }

        return taskList;
    }

    /**
     * 统计任务类型、状态对应数量信息
     *
     * @param taskState
     * @param taskTypeId
     * @param taskExecId
     * @param tag
     * @param projectId
     * @return
     */
    private Map<String, Object> getTaskCount(Integer taskState, String taskTypeId, String taskExecId, Integer tag,
                                             String projectId) {
        if (CharSequenceUtil.isBlank(taskExecId)) {
            return new HashMap<>(16);
        }
        // 将项目置空
        if (Constants.PROJECT_ALL.equals(projectId)) {
            projectId = "";
        }
        List<Map<String, Object>> countInfo;
        // 获取子类型列表
        List<String> childList = getChildrenId(taskTypeId);
        // 我的待办
        if (tag == TaskTagEnum.MYSELF.getCode()) {
            countInfo = taskMapper.countTaskByAssignerIdAndTaskTypeId(taskExecId.equals("all") ? "" : taskExecId, projectId, childList);
        } else {
            // 查看所有
            countInfo = taskMapper.countTaskAllByIdAndTypeList(taskExecId.equals("all") ? "" : taskExecId, projectId, childList);
        }
        // 统计任务 查出任务大类
        List<PortalTaskCode> codes = taskMapper.getTaskTypeList();
        for (PortalTaskCode node : codes) {
            if (CharSequenceUtil.isNotEmpty(node.getBelongto()) || !node.getCode().equals(taskTypeId)) {
                continue;
            }
            Map<String, Object> param = new HashMap<>(TaskBoardUtil.getMapInitCapacity(6));
            param.put("title", node.getText());
            param.put("id", node.getCode());
            param.put("received", 0);
            param.put("running", 0);
            param.put("done", 0);
            param.put("error", 0);

            for (Map<String, Object> d : countInfo) {
                int state = Integer.parseInt(d.get("taskState").toString());
                int count = Integer.parseInt(d.get("count").toString());
                if (state == TaskStateEnum.recevied.getCode()) {
                    param.put("received", (int) param.get("received") + count);
                } else if (state == TaskStateEnum.running.getCode()) {
                    param.put("running", (int) param.get("running") + count);
                } else if (state == TaskStateEnum.done.getCode()) {
                    param.put("done", (int) param.get("done") + count);
                } else if (state == TaskStateEnum.error.getCode()) {
                    param.put("error", (int) param.get("error") + count);
                }
            }
            // @SS为了满足提的需求，未来不需要时，删除此行代码。自动装箱与自动拆箱
            param.put("received", (Integer) param.get("received") + (Integer) param.get("error"));
            // end

            return param;
        }

        return new HashMap<>(16);
    }

    /**
     * 获取传入类型id列表下所有子类型列表，包括传入列表
     *
     * @param children
     * @return
     */
    List<String> getChildrenId(String id) {
        if (id == null) {
            return null;
        }
        List<String> res = new ArrayList<>();
        res.add(id);
        List<String> children = taskMapper.getChildrenTaskIdById(id);
        for (String child : children) {
            res.addAll(getChildrenId(child));
        }

        return res;
    }

    /**
     *
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Restful saveOrUpdateWithValidation(List<TaskVO> portalTaskVoList) {
        ResponseEntity<String> res = dasIamApi.getRoleList(1, 100);
        if (res.getStatusCode().value() != HttpStatus.OK.value()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("获取可分配用户列表失败").build();
        }
        String data = res.getBody();
        Map<String, Object> resData = JSONUtil.toBean(data, Map.class);
        Map<String, Object> resData1 = (Map<String, Object>) resData.get("data");
        List<Role> roleList = JSONUtil.toList(resData1.getOrDefault("data", new ArrayList<>()).toString(), Role.class);
        Optional<Role> optionRoleList = roleList.stream().filter((role) -> {
            return Constants.PM.equals(role.getCode());
        }).findFirst();
        if (!optionRoleList.isPresent()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("角色编码不存在").build();
        }

        ResponseEntity<String> userListResponseEntity = dasIamApi.getUserListByRoleCode(null,
                optionRoleList.get().getId());
        if (userListResponseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("获取可分配用户列表失败").build();
        }
        String userResData = userListResponseEntity.getBody();
        Map<String, Object> userResDataMap = JSONUtil.toBean(userResData, Map.class);
        List<User> userList = JSONUtil.toList(userResDataMap.getOrDefault("data", new ArrayList<>()).toString(), User.class);
        if (CollUtil.isEmpty(userList) || userList.size() > 1) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("项目经理数量不正确").build();
        }

        List<PortalTaskInfo> taskInfoList = new ArrayList<>();
        List<PortalTaskActivity> taskActivityList = new ArrayList<>();
        User user = userList.get(0);

        for (TaskVO portalTaskVO : portalTaskVoList) {
            String taskId = portalTaskVO.getId();
            PortalTaskInfo oldTask = getTaskById(taskId).getData();
            // 组装任务
            PortalTaskInfo taskInfo = assembleTaskInfoByPortalTaskVOAndUser(portalTaskVO, user);
            // 组装活动
            boolean isAdd = oldTask == null;
            PortalTaskActivity activity = getTaskActivityByTaskInfo(taskInfo, user, isAdd);
            taskActivityList.add(activity);
            if (!isAdd) {
                taskMapper.updateById(taskInfo);
                continue;
            }
            // 新增时
            taskInfo.setCreateTime(taskInfo.getUpdateTime());
            taskInfoList.add(taskInfo);
        }
        if (CollUtil.isNotEmpty(taskActivityList)) {
            taskActivityMapper.insertBatchSomeColumn(taskActivityList);
        }
        if (CollUtil.isNotEmpty(taskInfoList)) {
            taskMapper.insertBatchSomeColumn(taskInfoList);
        }

        return Restful.builder().code(Restful.CODE_OK).msg("处理数据成功").build();
    }

    private PortalTaskInfo assembleTaskInfoByPortalTaskVOAndUser(TaskVO taskVO, User user) {
        String taskId = taskVO.getId();
        String projectName = taskVO.getProjectName();
        String taskTitle = taskVO.getTitle();
        Integer taskLevel = taskVO.getTaskLevel();
        Date taskStartTime = taskVO.getTaskStartTime();
        Date taskEndTime = taskVO.getTaskEndTime();
        String taskParentId = taskVO.getTaskParentId() == null || taskVO.getTaskParentId().isEmpty() ? null : taskVO.getTaskParentId();
        String storyId = taskVO.getStoryId() == null || taskVO.getStoryId().isEmpty() ? null : taskVO.getStoryId();
        String userAccount = user.getAccount();

        PortalTaskInfo taskInfo = new PortalTaskInfo();
        taskInfo.setTaskId(taskId);
        taskInfo.setTaskTitle(taskTitle);
        taskInfo.setTaskLevel(taskLevel);
        taskInfo.setTaskStartTime(taskStartTime);
        taskInfo.setTaskEndTime(taskEndTime);
        taskInfo.setTaskParentId(taskParentId);
        taskInfo.setStoryId(storyId);
        taskInfo.setTaskState(TaskStateEnum.recevied.getCode());
        taskInfo.setCompletionPer(0);
        if (CharSequenceUtil.isEmpty(taskVO.getTypeId())) {
            taskInfo.setTaskTypeId(Constants.TASK_TYPE_SERVICE);
        } else {
            taskInfo.setTaskTypeId(taskVO.getTypeId());
        }

        taskInfo.setTaskDesc(taskVO.getDescription());
        Date nowDate = new Date();
        taskInfo.setUpdateTime(nowDate);
        taskInfo.setTaskNote(taskVO.getNote());
        taskInfo.setTaskContactId(taskVO.getTaskContactId());
        taskInfo.setTaskAssignerId(userAccount);
        taskInfo.setCreateAccount(userAccount);
        String taskExecId = taskVO.getTaskExecId();
        taskExecId = CharSequenceUtil.isEmpty(taskExecId) ? "" : taskExecId;
        taskInfo.setTaskExecId(taskExecId);
        taskInfo.setTeamId("efg");
        taskInfo.setProjectId(projectName);

        return taskInfo;
    }

    private PortalTaskActivity getTaskActivityByTaskInfo(PortalTaskInfo taskInfo, User user, boolean isAdd) {
        String userName = user.getName();
        String userAccount = user.getAccount();

        PortalTaskActivity activity = new PortalTaskActivity();

        activity.setId(IdUtil.getSnowflakeNextIdStr());
        activity.setTaskExecId(taskInfo.getTaskExecId());
        activity.setProjectId(taskInfo.getProjectId());
        activity.setTaskId(taskInfo.getTaskId());

        if (isAdd) {
            activity.setTaskTitle(userName + "获得了任务" + taskInfo.getTaskTitle());
        } else {
            activity.setTaskTitle(userName + "修改了任务" + taskInfo.getTaskTitle());
        }

        activity.setOperatorName(userName);

        activity.setOperatorAccount(userAccount);
        activity.setCreateTime(new Date());
        activity.setAvatar("");

        return activity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delTask(String taskId) {
        return taskMapper.deleteById(taskId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer updateTask(TaskUpdateVO taskUpdateVO) {
        try {
            PortalTaskInfo info = new PortalTaskInfo();
            info.setTaskTitle(taskUpdateVO.getTaskTitle());
            info.setTaskState(taskUpdateVO.getTaskState());
            info.setCompletionPer(taskUpdateVO.getCompletionPer());
            info.setTaskTypeId(taskUpdateVO.getTaskTypeId());
            info.setTaskDesc(taskUpdateVO.getTaskDesc());

            if (info.getTaskState() == TaskStateEnum.done.getCode()) {
                info.setTaskEndTime(new Date());
            } else {
                info.setTaskEndTime(DateUtil.parse(taskUpdateVO.getTaskEndTime()).toJdkDate());
            }
            info.setUpdateTime(new Date());
            info.setTaskExecId(taskUpdateVO.getTaskExecId());
            // 增加异常信息
            info.setTaskErrorMsg(taskUpdateVO.getTaskErrorMsg());

            QueryWrapper<PortalTaskInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("task_id", taskUpdateVO.getTaskId());
            return taskMapper.update(info, queryWrapper);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Map<String, Object>> getActivity(String keyWord, String projectId, String taskId) {
        QueryWrapper<PortalTaskActivity> queryWrapper = new QueryWrapper<>();
        if (CharSequenceUtil.isNotBlank(keyWord)) {
            queryWrapper.like("task_title", keyWord);
        }
        if (CharSequenceUtil.isNotEmpty(projectId) && !Constants.TASK_ACTIVITY_TYPE.equals(projectId)) {
            queryWrapper.eq("project_id", projectId);
        }
        if (CharSequenceUtil.isNotEmpty(taskId)) {
            queryWrapper.eq("task_id", taskId);
        }
        // queryWrapper.last("limit 6");
        queryWrapper.orderByDesc("create_time");
        List<PortalTaskActivity> list = taskActivityMapper.selectList(queryWrapper);
        List<Map<String, Object>> mapList = new ArrayList<>();
        for (PortalTaskActivity activity : list) {
            Map<String, Object> params = new HashMap<>(TaskBoardUtil.getMapInitCapacity(6));
            params.put("id", activity.getId());
            params.put("taskTitle", activity.getTaskTitle());
            params.put("operatorAccount", activity.getOperatorAccount());
            params.put("operatorName", activity.getOperatorName());
            // 将Date类型转换为LocalDateTime类型
            LocalDateTime pastTime = LocalDateTime.ofInstant(activity.getCreateTime().toInstant(),
                    ZoneId.systemDefault());
            LocalDateTime now = LocalDateTime.now();
            // 计算时间差
            Duration duration = Duration.between(pastTime, now);
            // 获取小时差
            long hours = duration.toHours();
            long minute = duration.toMinutes();
            if (hours >= 24) {
                params.put("createTime", hours / 24 + " " + "day ago");
            } else if (hours >= 1) {
                params.put("createTime", hours + " " + "hours ago");
            }
            if (minute < 60) {
                params.put("createTime", minute + " " + "minute ago");
            }

            String userId = activity.getOperatorAccount();
            ResponseEntity<String> execEntity = dasIamApi.getUser(userId, "");
            if (execEntity.getStatusCode().value() != HttpStatus.OK.value()) {
                throw new RuntimeException("获取用户信息失败");
            }
            String body = execEntity.getBody();
            JSONObject jsonObject = JSONObject.parseObject(body);
            JSONObject dataObject = jsonObject.getJSONObject("data");
            User execer = JSONObject.toJavaObject(dataObject, User.class);
            String avatarUrl = execer.getAvatar();
            if (CharSequenceUtil.isNotEmpty(avatarUrl)) {
                activity.setAvatar(avatarUrl);
            }
            mapList.add(params);
        }
        return mapList;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer addTaskActiveInfo(TaskActivityVO activityVO) {
        String taskId = activityVO.getTaskId();
        QueryWrapper<PortalTaskInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_id", taskId);
        PortalTaskInfo info = taskMapper.selectOne(queryWrapper);
        PortalTaskActivity portalActivity = getTaskActivityByVo(activityVO);

        if (!info.getTaskState().equals(activityVO.getTaskState())) {
            portalActivity.setTaskTitle(activityVO.getOperatorName() + "更改了" + activityVO.getTaskTitle() + "的状态");
            taskActivityMapper.insert(portalActivity);
        }
        if (!info.getCompletionPer().equals(activityVO.getCompletionPer())) {
            portalActivity.setTaskTitle(activityVO.getOperatorName() + "更改了" + activityVO.getTaskTitle() + "的进度为"
                    + activityVO.getCompletionPer() + "%");
            taskActivityMapper.insert(portalActivity);
        }
        if (!info.getTaskDesc().equals(activityVO.getTaskDesc())) {
            portalActivity.setTaskTitle(activityVO.getOperatorName() + "修改了" + activityVO.getTaskTitle() + "的任务描述信息为"
                    + activityVO.getTaskDesc());
            taskActivityMapper.insert(portalActivity);
        }
        if (!info.getTaskExecId().equals(activityVO.getTaskExecId())) {
            ResponseEntity<String> execerEntity = dasIamApi.getUser(activityVO.getTaskExecId(), "");
            if (execerEntity.getStatusCode().value() != HttpStatus.OK.value()) {
                throw new RuntimeException("获取用户信息失败");
            }
            String exexerBody = execerEntity.getBody();
            JSONObject jsonObject = JSONObject.parseObject(exexerBody);
            JSONObject dataObject = jsonObject.getJSONObject("data");
            User execer = JSONObject.toJavaObject(dataObject, User.class);
            portalActivity.setTaskTitle(
                    activityVO.getOperatorName() + "下发" + activityVO.getTaskTitle() + "到" + execer.getName());
            taskActivityMapper.insert(portalActivity);
        }
        if (info.getTaskEndTime().compareTo(DateUtil.parse(activityVO.getTaskEndTime()).toJdkDate()) != 0) {
            portalActivity.setTaskTitle(activityVO.getOperatorName() + "修改了" + activityVO.getTaskTitle() + "的任务结束时间为："
                    + activityVO.getTaskEndTime());
            taskActivityMapper.insert(portalActivity);
        }

        return 1;
    }

    @Override
    public Restful<List<PortalTaskInfo>> getTaskList(String projectId) {
        QueryWrapper<PortalTaskInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_id", projectId);
        List<PortalTaskInfo> taskList = taskMapper.selectList(queryWrapper);
        return Restful.<List<PortalTaskInfo>>builder().code(Restful.CODE_OK).data(taskList).build();
    }

    @Override
    public List<PortalTaskInfo> getTaskByTypeAndProject(String treeId, String projectId) {
        QueryWrapper<PortalTaskInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_type_id", treeId).eq("project_id", projectId);
        return taskMapper.selectList(queryWrapper);
    }

    private PortalTaskActivity getTaskActivityByVo(TaskActivityVO taskActivityVo) {
        PortalTaskActivity taskActivity = new PortalTaskActivity();
        taskActivity.setId(IdUtil.getSnowflakeNextId() + "");
        taskActivity.setOperatorAccount(taskActivityVo.getOperatorAccount());
        taskActivity.setOperatorName(taskActivityVo.getOperatorName());
        taskActivity.setProjectId(taskActivityVo.getProjectId());
        taskActivity.setTaskId(taskActivityVo.getTaskId());
        taskActivity.setCreateTime(new Date());

        return taskActivity;
    }

    @Override
    public Restful analysis(String userId) {
        // 获取当前用户参与工程列表
        List<String> projectList = taskMapper.getProjectListByExecId(userId);
        // 每个工程任务数量
        for (String projectId: projectList) {
            QueryWrapper<PortalTaskInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("project_id", projectId).select("task_title", "task_state");
        }
        return null;
    }

    @Override
    public Restful getTaskProjectList(String userId) {
        List<String> projectList = taskMapper.getProjectListByAssignerOrExecId(userId);
        return Restful.builder().code(Restful.CODE_OK).data(projectList).build();
    }

}
