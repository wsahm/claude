package com.sunsheen.mom.task.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.pojo.PortalTaskCode;
import com.sunsheen.mom.task.pojo.PortalTaskInfo;
import com.sunsheen.mom.task.pojo.TreeData;
import com.sunsheen.mom.task.pojo.vo.TaskActivityVO;
import com.sunsheen.mom.task.pojo.vo.TaskUpdateVO;
import com.sunsheen.mom.task.pojo.vo.TaskVO;
import com.sunsheen.mom.task.utils.Result;

import java.util.List;
import java.util.Map;

public interface TaskService {
    // 查询任务流程图
    Result getTaskFlowChart(Map<String, Object> param);

    // 获取任务状态统计
    Result getTaskStateCount(String projectId);

    // 获取任务进度
    Result getProjectProgress(String projectId);

    // 根据名称搜索任务
    Result getTaskByTaskId(String taskId);

    // 给前置节点标记错误
    Result setPreNodeError(Map<String, Object> param);

    // 给前置节点标记正常
    Result setPreNodeNormal(Map<String, Object> param);

    // 获取前置任务信息
    Result getPreTaskInfo(String taskId);

    // 获取任务关联关系
    Result getRelateByTaskId(String taskId);

    /**
     * 获取菜单
     *
     * @return
     */
    List<TreeData> getTaskMenu();

    /**
     * 获取任务类型
     *
     * @return
     */
    List<PortalTaskCode> getTaskType();

    /**
     * @param projectId
     * @return
     */
    Restful getTaskList(String projectId);

    /**
     * 新增任务
     *
     * @param portalTaskVO
     * @return
     */
    Restful saveOrUpdateWithValidation(List<TaskVO> portalTaskVoList);

    /**
     * 更新任务
     *
     * @param taskUpdateVO
     * @return
     */
    Integer updateTask(TaskUpdateVO taskUpdateVO);

    /**
     * 删除任务
     *
     * @param taskId
     * @return
     */
    Integer delTask(String taskId);

    /**
     * 根据任务状态、类型等查询数据
     *
     * @param taskState  任务状态
     * @param taskExecId 执行人id
     * @param taskTypeId 任务类型
     * @param tag        区分执行与所有(执行+分配)
     * @param projectId  工程id
     * @param taskTitle  任务标题
     * @version v2 目前页面右侧点击任务状态等，使用中
     * @return
     */
    Map<String, Object> getTaskByExecId(Integer taskState, String taskTypeId, String taskExecId, Integer tag,
                                        String projectId, String taskTitle, Integer pageNum, Integer pageSize);

    /**
     * 获取任务活动信息
     *
     * @param keyWord
     * @param projectId
     * @param taskId
     * @return
     */
    List<Map<String, Object>> getActivity(String keyWord, String projectId, String taskId);

    /**
     * 左侧菜单栏点击，根据任务类型获取任务(不区分任务状态)
     *
     * @param tag        0代表我的待办，1代表查看所有
     * @param taskTypeId 任务类型
     * @param taskExecId 执行人
     * @param projectId  所属工程
     * @version v2
     * @return
     */
    Map<String, Object> getTaskByTaskType(Integer tag, String taskTypeId, String taskExecId, String projectId,
                                          String taskTitle, Integer pageNum, Integer pageSize);

    /**
     * 增加任务活动
     *
     * @param activityVO
     * @return
     */
    Integer addTaskActiveInfo(TaskActivityVO activityVO);

    /**
     * 获取任务根据任务类型和项目
     *
     * @param treeId
     * @param projectId
     * @return
     */
    List<PortalTaskInfo> getTaskByTypeAndProject(String treeId, String projectId);

    Restful<PortalTaskInfo> getTaskById(String taskId);

    Restful analysis(String userId);

    /**
     * @param userId
     * @return
     */
    Restful getTaskProjectList(String userId);
}
