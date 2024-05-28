package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.PortalTaskCode;
import com.sunsheen.mom.task.pojo.PortalTaskInfo;
import com.sunsheen.mom.task.pojo.TreeData;
import com.sunsheen.mom.task.pojo.entity.ProjectInfo;
import com.sunsheen.mom.task.pojo.entity.TaskEdge;
import com.sunsheen.mom.task.pojo.entity.TaskInfo;
import com.sunsheen.mom.task.pojo.entity.TaskNode;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface TaskMapper extends EasyBaseMapper<PortalTaskInfo> {
    List<TaskNode> getTaskNodesByCondition(Map<String, Object> param);
    List<TaskEdge> getTaskEdgesByCondition(Map<String, Object> param);
    @MapKey("task_state")
    List<Map<String, Object>> getTaskStateCount(String projectId);
    ProjectInfo getProjectInfoByProjectId(String projectId);
    List<TaskInfo> getTaskByTitle(@Param("projectId") String projectId, @Param("taskTitle") String taskTitle);
    TaskInfo getTaskById(String taskId);
    int setPreNodeError(Map<String, Object> param);
    int setPreNodeNormal(Map<String, Object> param);
    List<String> getPreTaskId(String taskId);

    /**
     * 查询菜单信息
     * @return
     */
    List<TreeData> selectPortalMenu();
    /**
     * 查看所有
     * @param taskExecId
     * @param projectId
     * @param children
     * @return
     */
    List<Map<String, Object>> countTaskAllByIdAndTypeList(@Param("taskExecId")String taskExecId, @Param("projectId")String projectId, @Param("children") List<String> children);
    /**
     * 我的待办
     * @param taskExecId
     * @param projectId
     * @param children
     * @return
     */
    List<Map<String, Object>> countTaskByAssignerIdAndTaskTypeId(@Param("taskExecId") String taskExecId,@Param("projectId")String projectId,@Param("children") List<String> children);
    /**
     * 根据执行人、任务类型、所属项目等获取任务信息
     * @param params
     * @return
     */
    List<PortalTaskInfo> selectTask(Map<String, Object> params);
    /**
     * 获取任务类型列表
     * @return
     */
    List<PortalTaskCode> selectTaskType();
    /**
     * 某工程下某个域所属场景具有的人数量
     * @param domainId
     * @param projectId
     * @return
     */
    Integer countRole(@Param("domainId") String domainId, @Param("projectId") String projectId);
    /**
     * 获取当前工程所属场景的域名数量（因为场景可能没有分配域名）
     * @param projectId
     * @return
     */
    Integer countDomain(String projectId);
    /**
     * 获取当前工程下，大域所对应场景id，现为工程下分为五大域
     * @param domainId
     * @param projectId
     * @return
     */
    String selectBusinessSceneIdByParams(@Param("domainId") String domainId, @Param("projectId") String projectId);

    /**
     * 根据id获取任务类型名
     * @param taskTypeId
     * @return
     */
    String selectTaskTypeById(String  taskTypeId);
    /**
     * 获取子类型id列表
     * @param id
     * @return
     */
    @Select("select code from portal_task_code where belongto = #{id}")
    List<String> getChildrenTaskIdById(String id);
    /**
     * 获取任务类型id（大类）
     * @return
     */
    @Select("select code from portal_task_code where belongto is null or belongto = ''")
    List<String> getTaskTypeIdList();
    /**
     * 获取任务大类信息
     * @return
     */
    @Select("select code,text,memo,belongto,sequence from portal_task_code where belongto is null or belongto = ''")
    List<PortalTaskCode> getTaskTypeList();

    @Select("select project_id from portal_task_info where task_exec_id = #{userId} group by project_id")
    List<String> getProjectListByExecId(@Param("userId") String userId);

    @Select("select project_id from portal_task_info where task_assigner_id = #{userId} group by project_id")
    List<String> getProjectListByAssignerId(@Param("userId") String userId);

    @Select("select project_id from portal_task_info where task_assigner_id = #{userId} or task_exec_id = #{userId} group by project_id")
    List<String> getProjectListByAssignerOrExecId(@Param("userId") String userId);

    /**
     * 每个项目的任务数量
     * @param projectId
     * @return
     */
    @Select("select count(*) from portal_task_info where project_id=#{projectId}")
    List<Integer> getTaskListByProjectId(@Param("projectId") String projectId);
}
