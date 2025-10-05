package com.sunsheen.mom.design.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.api.MomrcApi;
import com.sunsheen.mom.design.pojo.dto.TaskFileDto;
import com.sunsheen.mom.design.pojo.entity.Recommend;
import com.sunsheen.mom.design.pojo.entity.UmlData;
import com.sunsheen.mom.design.repository.RecommendRepository;
import com.sunsheen.mom.design.repository.UmlDataRepository;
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
    @Autowired
    private RecommendRepository recommendRepository;
    @Autowired
    private UmlDataRepository umlDataRepository;

    public TaskServiceImpl(MomrcApi momrcApi) {
        this.momrcApi = momrcApi;
    }

    @Override
    public SseEmitter pullAndParse(String taskId, String projectId) {
        ResponseEntity<Restful<TaskFileDto[]>> response = momrcApi.getFileUrl(taskId);
        // 获取data数组
        TaskFileDto[] data = response.getBody().getData();
        for(TaskFileDto taskFileDto:data){
            String fileUrl = taskFileDto.getFileUrl();
            String fileSuffix = getFileSuffix(taskFileDto.getFileName());
            // 解析data文件
            if ("data".equals(fileSuffix)){
                // 获取Json文件
                ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
                byte[] fileData = fileResponse.getBody();
                try {
                    // 转换为String
                    String jsonString = new String(fileData, StandardCharsets.UTF_8);
                    SseEmitter sseEmitter = SseSession.AddSse(taskId);
                    new Thread(()->{
                        try {
                            // 解析数据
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
            }else if ("rec".equals(fileSuffix)){
                ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
                byte[] fileData = fileResponse.getBody();
                String jsonString = new String(fileData, StandardCharsets.UTF_8);
                Recommend byProjectIdRecommend = recommendRepository.findByProjectId(projectId);
                if (byProjectIdRecommend!=null){
                    byProjectIdRecommend.setContent(jsonString);
                    recommendRepository.save(byProjectIdRecommend);
                }else {
                    Recommend recommend = new Recommend();
                    recommend.setContent(jsonString);
                    recommend.setProjectId(projectId);
                    recommendRepository.save(recommend);
                }
            } else if ("xml".equals(fileSuffix)) {
                ResponseEntity<byte[]> fileResponse = momrcApi.getFile(fileUrl);
                byte[] fileData = fileResponse.getBody();
                String FileString = new String(fileData, StandardCharsets.UTF_8);
                umlDataRepository.save(new UmlData("1",FileString));
            }
        }
        return null;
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
