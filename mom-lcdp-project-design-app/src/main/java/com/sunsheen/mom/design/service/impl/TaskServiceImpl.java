package com.sunsheen.mom.design.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.api.MomrcApi;
import com.sunsheen.mom.design.pojo.dto.TaskFileDto;
import com.sunsheen.mom.design.service.TaskService;
import com.sunsheen.mom.design.util.EnterpriseDataParser;
import com.sunsheen.mom.design.util.SseSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.nio.charset.StandardCharsets;

@Service
public class TaskServiceImpl implements TaskService {
    private final MomrcApi momrcApi;

    @Autowired
    private EnterpriseDataParser factoryDataParser;

    public TaskServiceImpl(MomrcApi momrcApi) {
        this.momrcApi = momrcApi;
    }

    @Override
    public SseEmitter pullAndParse(String taskId, String projectId) {
        ResponseEntity<Restful<TaskFileDto[]>> response = momrcApi.getFileUrl(taskId);
        // 获取data数组
        TaskFileDto[] data = response.getBody().getData();
        String fileUrl = data[0].getFileUrl();
        // 获取Json文件
        ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
        byte[] fileData = fileResponse.getBody();
        try {
            // 转换为String
            String jsonString = new String(fileData, StandardCharsets.UTF_8);
            SseEmitter sseEmitter = SseSession.AddSse(taskId);
            new Thread(()->{
                try {
                    factoryDataParser.parseData(jsonString, projectId, taskId);
                    SseSession.RemoveSse(taskId);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).start();
            return sseEmitter;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


}
