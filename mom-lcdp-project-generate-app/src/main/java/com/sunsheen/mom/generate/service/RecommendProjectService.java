package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.generate.pojo.dto.recommend.DownloadResourceDto;
import com.sunsheen.mom.generate.pojo.dto.recommend.ProjectSimilarityDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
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
    List<TreeViewDto> recommend(MultipartFile file);

    /**
     * 下载指定项目中的指定场景单元资源
     * @param params
     * @return
     */
    File download(List<DownloadResourceDto> params);
}
