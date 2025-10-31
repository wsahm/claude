package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.Log;
import com.sunsheen.mom.design.pojo.entity.Task;
import com.sunsheen.mom.design.repository.LogRepository;
import com.sunsheen.mom.design.repository.TaskRespository;
import com.sunsheen.mom.design.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class LogImpl implements LogService {
    @Autowired
    private LogRepository logRepository;
    @Autowired
    private TaskRespository taskRespository;

    @Override
    public Restful getSystemOperationLog(String taskId, String userId) {
        /// 查询指定任务和执行人的日志
//        Task task = taskRespository.findByTaskIdAndExecId(taskId, userId);
//        if (task != null) {
//            List<Log> logs = logRepository.findByUnionIdOrderByOperTimeDesc(task.getId());
//            if (!logs.isEmpty()) {
//                List<Object> list = new ArrayList<>();
//                for (Log log : logs) {
//                    Map<String, Object> map = new HashMap<>();
//                    map.put("id", log.getId());
//                    map.put("account", log.getOperName());
//                    map.put("log", log.getContent());
//                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//                    map.put("datetime", log.getOperTime().format(formatter));
//                    list.add(map);
//                }
//                return Restful.ok("查询成功", list);
//            }
//            else {
//                return Restful.ok("查询成功", null);
//            }
//        }
//        return Restful.error("未查询到日志ID！");
        /// 查询任务所属工程的所有操作日志
        Task execTask = taskRespository.findByTaskIdAndExecId(taskId, userId);
        if (execTask == null) {
            return Restful.error("项目操作日志查询失败，没有找到任务与执行人匹配的任务！");
        }
        List<Task> taskList = taskRespository.findByProjectId(execTask.getProjectId());
        List<Log> projectLogs = new ArrayList<>();
        for (Task task : taskList) {
            List<Log> logs = logRepository.findByUnionIdOrderByOperTimeDesc(task.getId());
            if (!logs.isEmpty()) {
                projectLogs.addAll(logs);
            }
        }
        // 所有日志按照时间顺序降序排列
        projectLogs.sort(Comparator.comparing(Log::getOperTime, Comparator.reverseOrder()));
        // 组织返回信息
        List<Object> list = new ArrayList<>();
        if (!projectLogs.isEmpty()) {
            for (Log log : projectLogs) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", log.getId());
                map.put("account", log.getOperName());
                map.put("log", log.getContent());
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                map.put("datetime", log.getOperTime().format(formatter));
                list.add(map);
            }
        }
        return Restful.ok("查询成功", list);
    }
}
