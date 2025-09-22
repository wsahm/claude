package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.generate.pojo.dto.recommend.ProjectSimilarityDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

/**
 * 推荐工程
 */
public interface RecommendProjectService {
    /**
     * 根据目标工程的json从历史工程中推荐
     */
    File recommend(MultipartFile file);
    File zipProjectResource(List<ProjectSimilarityDto> recommendProjects);
}
