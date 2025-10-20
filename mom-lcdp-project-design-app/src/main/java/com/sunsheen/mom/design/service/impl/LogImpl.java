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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LogImpl implements LogService {
    @Autowired
    private LogRepository logRepository;
    @Autowired
    private TaskRespository taskRespository;

    @Override
    public Restful getSystemOperationLog(String taskId, String userId) {
        Task task = taskRespository.findByTaskIdAndExecId(taskId, userId);
        if (task != null) {
            List<Log> logs = logRepository.findByUnionIdOrderByOperTimeDesc(task.getId());
            if (!logs.isEmpty()) {
                List<Object> list = new ArrayList<>();
                for (Log log : logs) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", log.getId());
                    map.put("account", log.getOperName());
                    map.put("log", log.getContent());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    map.put("datetime", log.getOperTime().format(formatter));
                    list.add(map);
                }
                return Restful.ok("查询成功", list);
            }
            else {
                return Restful.ok("查询成功", null);
            }
        }
        return Restful.error("未查询到日志ID！");
    }
}
