package com.sunsheen.mom.design.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface TaskService {
    SseEmitter pullAndParse(String taskId, String projectId);
}
