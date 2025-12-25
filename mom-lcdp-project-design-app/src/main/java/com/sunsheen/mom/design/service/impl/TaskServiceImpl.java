package com.sunsheen.mom.design.service.impl;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.api.MomrcApi;
import com.sunsheen.mom.design.pojo.dto.TaskDetailDto;
import com.sunsheen.mom.design.pojo.dto.TaskFileDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.vo.SseInfoVo;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.SceneService;
import com.sunsheen.mom.design.service.TaskService;
import com.sunsheen.mom.design.util.EnterpriseDataParser;
import com.sunsheen.mom.design.util.LogUtil;
import com.sunsheen.mom.design.util.SseSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {
    private final MomrcApi momrcApi;
    @Autowired
    private LogUtil logUtil;
    @Autowired
    private EnterpriseDataParser factoryDataParser;
    @Autowired
    private RecommendRepository recommendRepository;
    @Autowired
    private UmlDataRepository umlDataRepository;
    @Autowired
    private TaskRespository taskRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private SceneService sceneService;
    @Autowired
    private PreOutcomeDataRepository preOutcomeDataRepository;

    public TaskServiceImpl(MomrcApi momrcApi) {
        this.momrcApi = momrcApi;
    }

    @Override
    public Restful getTaskInfo(String taskId) {
        Restful restful = new Restful();
        ResponseEntity<Restful<TaskDetailDto>> responseEntity = momrcApi.getTaskDetail(taskId);
        if (!responseEntity.getStatusCode().is2xxSuccessful()) {
            restful.setData(new TaskDetailDto());
            return restful;
        }
        TaskDetailDto taskDetailDto = responseEntity.getBody().getData();
        if (taskDetailDto == null) {
            restful.setData(new TaskDetailDto());
            return restful;
        }
        Task task = taskRepository.findByTaskIdAndExecId(taskDetailDto.getId(), taskDetailDto.getTaskExecId());
        if (task == null) {
            task = new Task();
            task.setTaskId(taskDetailDto.getId());
            task.setExecId(taskDetailDto.getTaskExecId());
        }
        task.setProjectId(taskDetailDto.getProjectId());
        task.setName(taskDetailDto.getTaskTitle());
        task.setDescription(taskDetailDto.getTaskDesc());
        task.setLevel(taskDetailDto.getTaskLevel());
        task.setStartTime(taskDetailDto.getTaskStartTime());
        task.setEndTime(taskDetailDto.getTaskEndTime());
        task.setUpdateTime(taskDetailDto.getUpdateTime());
        task.setExecName(taskDetailDto.getTaskExecName());
        taskRepository.save(task);
        // 设置任务表单id
        logUtil.setTask_u_id(task.getId());
        // 直接拉取工程信息
        pullAndParse(task.getTaskId(), task.getProjectId(), false,false);
        // 查询工程信息-获取工程名称
        Project project = projectRepository.findByMomrcProjectId(task.getProjectId());
        if (project != null) {
            taskDetailDto.setProjectName(project.getProjectName());
        }
        else {
            restful.setMsg(String.format("%s%s", "未查询到任务的工程信息！工程id：", task.getProjectId()));
        }
        restful.setData(taskDetailDto);
        return restful;
    }

    @Override
    public Restful checkPre(String taskId, String projectId) {
        ResponseEntity<Restful<TaskFileDto[]>> response = momrcApi.getFileUrl(taskId);
        // 获取data数组
        TaskFileDto[] data = response.getBody().getData();
        for (TaskFileDto taskFileDto : data) {
            String fileUrl = taskFileDto.getFileUrl();
            String fileSuffix = getFileSuffix(taskFileDto.getFileName());
            // 解析data文件
            if ("data".equals(fileSuffix)) {
                // 获取Json文件
                ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
                byte[] fileData = fileResponse.getBody();
                // 转换为String
                String jsonString = new String(fileData, StandardCharsets.UTF_8);

                PreOutcomeData preOutcomeData = preOutcomeDataRepository.findByTaskIdAndProjectId(taskId, projectId);
                if (preOutcomeData != null) {
                    if (!jsonString.equals(preOutcomeData.getContent())) {
                        return Restful.error("1.新增了一个业务对象：装机实物信息\n" +
                                "2.变更了业务规则:\n" +
                                "（1）完工之后生成单机单架次当前AO工序的装机实物信息\n" +
                                "（2）提供生成的实物信息的外部服务接口（查询条件：机型、批次、架次、AO编号）\n" +
                                "3.新增了一个场景单元：装机实物查询");
                    }
                }
            }
        }
        return Restful.ok("前置成果物未变更");
    }

    @Override
    public SseEmitter pullAndParse(String taskId, String projectId, boolean isSseConnect,Boolean isRefresh) {
        ResponseEntity<Restful<TaskFileDto[]>> response = momrcApi.getFileUrl(taskId);
        // 获取data数组
        TaskFileDto[] data = response.getBody().getData();
        SseEmitter sseEmitter = null;
        if (isSseConnect) {
            sseEmitter = SseSession.AddSse(taskId);
        }
        if (data == null || data.length == 0) { // 任务获取前置任务数据为空
            if (sseEmitter != null) {
                SseInfoVo sseInfoVo = new SseInfoVo();
                sseInfoVo.setOp("前置任务的成果物为空！");
                sseInfoVo.setPercentage(0);
                SseSession.SendSse(taskId, sseInfoVo);
                SseSession.completeSse(taskId);
            }
            return sseEmitter;
        }
        try {
            for (TaskFileDto taskFileDto : data) {
                String fileUrl = taskFileDto.getFileUrl();
                String fileSuffix = getFileSuffix(taskFileDto.getFileName());
                // 解析data文件
                if ("data".equals(fileSuffix)) {
                    // 获取Json文件
                    ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
                    byte[] fileData = fileResponse.getBody();
                    try {
                        // 转换为String
                        String jsonString = new String(fileData, StandardCharsets.UTF_8);
                        new Thread(() -> {
                            // 保存前置成果物
                            if (!jsonString.isEmpty() && isRefresh){
                                savePreOutcomeData(jsonString,taskId,projectId);
                            }
                            try {
                                // 解析数据
                                factoryDataParser.parseData(jsonString, projectId, taskId);
                            } catch (Exception e) {
                                SseInfoVo sseInfoVo = new SseInfoVo();
                                sseInfoVo.setOp("data数据解析存储异常！" + e.getMessage());
                                sseInfoVo.setPercentage(0);
                                SseSession.SendSse(taskId, sseInfoVo);
                                SseSession.completeSse(taskId);
                                e.printStackTrace();
                            }
                        }).start();
                    } catch (Exception e) {
                        SseInfoVo sseInfoVo = new SseInfoVo();
                        sseInfoVo.setOp("data数据解析存储线程异常！" + e.getMessage());
                        sseInfoVo.setPercentage(0);
                        SseSession.SendSse(taskId, sseInfoVo);
                        SseSession.completeSse(taskId);
                        e.printStackTrace();
                    }
                } else if ("rec".equals(fileSuffix)) {
                    ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
                    byte[] fileData = fileResponse.getBody();
                    String jsonString = new String(fileData, StandardCharsets.UTF_8);
                    Recommend byProjectIdRecommend = recommendRepository.findByProjectId(projectId);
                    if (byProjectIdRecommend != null) {
                        byProjectIdRecommend.setContent(jsonString);
                        recommendRepository.save(byProjectIdRecommend);
                    } else {
                        Recommend recommend = new Recommend();
                        recommend.setContent(jsonString);
                        recommend.setProjectId(projectId);
                        recommendRepository.save(recommend);
                    }
                } else if ("xml".equals(fileSuffix)) {
                    ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
                    byte[] fileData = fileResponse.getBody();
                    String FileString = new String(fileData, StandardCharsets.UTF_8);

                    // 项目下的每个场景存一份
                    List<Scene> sceneList = sceneService.getSceneListByProjectId(Integer.valueOf(projectId));
                    for (Scene scene : sceneList){
                        UmlData umlData = umlDataRepository.findByProjectIdAndSceneId(projectId,scene.getId());
                        if (umlData != null) {
                            umlData.setContent(FileString);
                        } else {
                            umlData = new UmlData();
                            umlData.setProjectId(projectId);
                            umlData.setContent(FileString);
                            umlData.setSceneId(scene.getId());
                        }
                        umlDataRepository.save(umlData);
                    }
                }
            }
        } catch (Exception e) {
            if (sseEmitter != null) {
                SseInfoVo sseInfoVo = new SseInfoVo();
                sseInfoVo.setOp("前置任务的成果物文件获取异常！");
                sseInfoVo.setPercentage(0);
                SseSession.SendSse(taskId, sseInfoVo);
                SseSession.completeSse(taskId);
            }
        }
        return sseEmitter;
    }

    private void savePreOutcomeData(String jsonStr,String taskId,String projectId) {
        PreOutcomeData byTaskIdAndProjectId = preOutcomeDataRepository.findByTaskIdAndProjectId(taskId, projectId);
        if (byTaskIdAndProjectId != null){
            byTaskIdAndProjectId.setContent(jsonStr);
            preOutcomeDataRepository.save(byTaskIdAndProjectId);
        }else {
            PreOutcomeData preOutcomeData = new PreOutcomeData();
            preOutcomeData.setContent(jsonStr);
            preOutcomeData.setProjectId(projectId);
            preOutcomeData.setTaskId(taskId);
            preOutcomeDataRepository.save(preOutcomeData);
        }
    }

    public String getFileSuffix(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }
}
