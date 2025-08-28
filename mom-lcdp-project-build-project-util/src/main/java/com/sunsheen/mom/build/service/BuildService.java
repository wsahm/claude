package com.sunsheen.mom.buildutil.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface BuildService {
    /**
     * 清理项目
     * @param projectName
     * @param type
     * @return
     */
    SseEmitter clean(String projectName, String type);

    /**
     * 打包项目
     * @param projectName
     * @param type
     * @return
     */
    SseEmitter packageProject(String projectName, String type);

    /**
     * 编译项目
     * @param projectName
     * @param type
     * @return
     */
    SseEmitter compile(String projectName, String type);

    /**
     * 推送项目
     * @param projectName
     * @param type
     */
    void push(String projectName, String type);
}
