package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface TaskService {
    SseEmitter pullAndParse(String taskId, String projectId, boolean isSseConnect,Boolean isRefresh);

    Restful getTaskInfo(String taskId);

    Restful checkPre(String taskId, String projectId);
}
