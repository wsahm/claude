package com.sunsheen.mom.design.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.api.MomDevelopmentApi;
import com.sunsheen.mom.design.pojo.dto.CustomMultipartFile;
import com.sunsheen.mom.design.pojo.dto.MomDevTreeNode;
import com.sunsheen.mom.design.pojo.entity.Recommend;
import com.sunsheen.mom.design.repository.RecommendRepository;
import com.sunsheen.mom.design.service.PageDesignService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class PageDesignServiceImpl implements PageDesignService {
    @Resource
    MomDevelopmentApi momDevelopmentApi;
    @Resource
    RecommendRepository recommendRepository;

    @Override
    public Restful getRecommandList() {
        Recommend recommend = recommendRepository.findById("1").orElse(null);
        String content = recommend.getContent();
        // 将字符串转换为 MultipartFile
        MultipartFile file = new CustomMultipartFile(
                "file",
                "data.json",
                "application/json",
                content.getBytes(StandardCharsets.UTF_8)
        );
        ResponseEntity<Restful<List<MomDevTreeNode>>> recommend1 = momDevelopmentApi.getRecommend(file);
        List<MomDevTreeNode> data = recommend1.getBody().getData();
        return Restful.builder().data(data).build();
    }
}
