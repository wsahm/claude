package com.sunsheen.mom.task.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpStatus;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.pojo.vo.TaskActivityVO;
import com.sunsheen.mom.task.pojo.vo.TaskUpdateVO;
import com.sunsheen.mom.task.pojo.vo.TaskVO;
import com.sunsheen.mom.task.service.TaskService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/task")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService portalTaskService) {
        this.taskService = portalTaskService;
    }

    @PostMapping("/taskFlowChart")
    public Result getTaskFlowChart(@RequestBody Map<String, Object> param) {
        return taskService.getTaskFlowChart(param);
    }

    @GetMapping("/getTaskStateCount")
    public Result getTaskStateCount(@RequestParam("projectId") String projectId) {
        return taskService.getTaskStateCount(projectId);
    }

    @GetMapping("/getProjectProgress")
    public Result getProjectProgress(@RequestParam("projectId") String projectId) {
        return taskService.getProjectProgress(projectId);
    }

    @GetMapping("/getTaskByTaskId")
    public Result getTaskByTaskId(@RequestParam("taskId") String taskId) {
        return taskService.getTaskByTaskId(taskId);
    }

    @PostMapping("/setPreNodeError")
    public Result setPreNodeError(@RequestBody Map<String, Object> param) {
        return taskService.setPreNodeError(param);
    }

    @GetMapping("/getPreTaskInfo")
    public Result getPreTaskInfo(@RequestParam("taskId") String taskId) {
        return taskService.getPreTaskInfo(taskId);
    }

    @PostMapping("/setPreNodeNormal")
    public Result setPreNodeNormal(@RequestBody Map<String, Object> param) {
        return taskService.setPreNodeNormal(param);
    }

    @GetMapping("/getRelateByTaskId")
    public Result getRelateByTaskId(@RequestParam("taskId") String taskId) {
        return taskService.getRelateByTaskId(taskId);
    }

    @GetMapping("/type")
    public Result getTaskType() {
        return new Result(HttpStatus.HTTP_OK, "查询成功", taskService.getTaskType());
    }

    @GetMapping("menu")
    public Result getTaskMenu() {
        return new Result(HttpStatus.HTTP_OK, "查询成功", taskService.getTaskMenu());
    }

    @GetMapping("/list/{projectId}")
    public Restful getTaskAll(@PathVariable("projectId") String projectId) {

        return taskService.getTaskList(projectId);
    }

    @PostMapping("/add")
    public Restful saveOrUpdateWithValidation(@RequestBody List<TaskVO> portalTaskVoList) {
        if (CollUtil.isEmpty(portalTaskVoList)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("参数不能为空").build();
        }
        return taskService.saveOrUpdateWithValidation(portalTaskVoList);

    }

    @PostMapping("update")
    public Restful updateTask(@RequestBody TaskUpdateVO taskUpdateVO) {
        if (BeanUtil.isEmpty(taskUpdateVO)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("参数不能为空").build();
        }
        int i = taskService.updateTask(taskUpdateVO);
        if (i > 0) {
            return Restful.builder().code(Restful.CODE_OK).build();
        }
        return Restful.builder().code(Restful.CODE_ERROR).msg("更新失败").build();
    }

    @DeleteMapping("/del/{taskId}")
    public Restful delTask(@PathVariable("taskId") String taskId) {
        if (CharSequenceUtil.isBlank(taskId)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("参数不能为空").build();
        }
        int i = taskService.delTask(taskId);
        if (i > 0) {
            return Restful.builder().code(Restful.CODE_OK).build();
        }
        return Restful.builder().code(Restful.CODE_ERROR).msg("删除失败").build();
    }

    @GetMapping("/project")
    public Restful project(@RequestParam("userId") String userId) {

        return taskService.getTaskProjectList(userId);
    }


    @GetMapping("/analysis")
    public Restful analysis(@RequestParam("userId") String userId) {

        return taskService.analysis(userId);
    }

    /**
     *
     * @param taskState  任务状态
     * @param userId
     * @param taskTypeId 任务类型
     * @param tag        0自己执行任务，1所有与自己相关
     * @param projectId
     * @param taskTitle  任务标题
     * @version v2
     * @return
     */
    @GetMapping("/get/{taskState}/{taskTypeId}/{userId}/{tag}/{projectId}")
    public Result getTaskByExecId(@PathVariable("taskState") Integer taskState, @PathVariable("userId") String userId,
                                  @PathVariable("taskTypeId") String taskTypeId, @PathVariable("tag") Integer tag,
                                  @PathVariable("projectId") String projectId,
                                  @RequestParam(name = "taskTitle", defaultValue = "") String taskTitle,
                                  @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        boolean flag = CharSequenceUtil.isNotBlank(userId) && tag != null && taskState != null
                && CharSequenceUtil.isNotBlank(taskTypeId) && CharSequenceUtil.isNotBlank(projectId);
        if (flag) {
            return new Result(HttpStatus.HTTP_OK, "查询成功",
                    taskService.getTaskByExecId(taskState, taskTypeId, userId, tag, projectId, taskTitle, pageNum, pageSize));
        }
        return new Result(HttpStatus.HTTP_NO_CONTENT, "参数不能为空", null);
    }

    /**
     * 根据类型查看任务
     *
     * @param userId
     * @param tag        0为自己执行任务，1为所有与自己相关任务
     * @param taskTypeId 任务类型
     * @param projectId  所属工程id
     * @version v2
     * @return
     */
    @GetMapping("/tag/{tag}/{userId}/{taskTypeId}/{projectId}")
    public Result getTaskBytTag(@PathVariable("userId") String userId, @PathVariable("tag") Integer tag,
                                @PathVariable("taskTypeId") String taskTypeId, @PathVariable("projectId") String projectId,
                                @RequestParam(name = "taskTitle", defaultValue = "") String taskTitle,
                                @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
                                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        boolean flag = CharSequenceUtil.isNotBlank(userId) && tag != null && CharSequenceUtil.isNotBlank(taskTypeId)
                && CharSequenceUtil.isNotBlank(projectId);
        if (flag) {
            return new Result(HttpStatus.HTTP_OK, "查询成功",
                    taskService.getTaskByTaskType(tag, taskTypeId, userId, projectId, taskTitle, pageNum, pageSize));
        }
        return new Result(HttpStatus.HTTP_NO_CONTENT, "参数不能为空", null);
    }

    @GetMapping("/getTaskByTreeId/{projectId}/{typeId}")
    public Result getTaskByTypeAndProject(@PathVariable("projectId") String projectId,
                                          @PathVariable("typeId") String typeId) {
        if (CharSequenceUtil.isNotEmpty(typeId) && CharSequenceUtil.isNotEmpty(projectId)) {
            Object data = taskService.getTaskByTypeAndProject(typeId, projectId);
            return new Result(HttpStatus.HTTP_OK, "查询成功", data);
        }
        return new Result(HttpStatus.HTTP_NO_CONTENT, "参数不能为空", null);
    }

    /**
     * 获取任务活动信息
     *
     * @param keyWord
     * @param projectId
     * @param taskId
     * @return /的形式不能被网关与swagger-ui识别
     */
    @GetMapping(value = { "/activity/{keyWord}/{projectId}", "/activity/{keyWord}/{projectId}/{taskId}",
            "/activity/{taskId}", "/activity/all/{projectId}" })
    public Result getActivity(@PathVariable(value = "keyWord", required = false) String keyWord,
                              @PathVariable(value = "projectId", required = false) String projectId,
                              @PathVariable(value = "taskId", required = false) String taskId) {
        return new Result(HttpStatus.HTTP_OK, "查询成功", taskService.getActivity(keyWord, projectId, taskId));
    }

    /**
     * 增加任务活动
     *
     * @param activity
     * @return
     */
    @PostMapping("activity-add")
    public Result addTaskActivity(@RequestBody TaskActivityVO activity) {
        if (BeanUtil.isNotEmpty(activity) && CharSequenceUtil.isNotEmpty(activity.getTaskId())) {

            return new Result(HttpStatus.HTTP_OK, "保存成功", taskService.addTaskActiveInfo(activity));
        }

        return new Result(HttpStatus.HTTP_NO_CONTENT, "参数不能为空", null);

    }
}
