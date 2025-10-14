package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

public interface SceneService {

    Restful create(AddDto sceneDto);

    Restful save(SceneDto sceneDto);

    Restful delete(String projectName, String code);

    Restful get(String projectName, String code);

    Restful getAll(String projectName);

    Restful rename(String projectName, String code, String name);

    Restful<File> zipHpk(String filename, List<String> codes);

	Restful<?> saveToBaseSource(String filename, String code);

    /**
     * 导入场景
     *
     * @param file
     * @param projectName
     * @param parentCode
     * @return
     */
    Restful<?> importHpk(MultipartFile file, String projectName, String parentCode);

    /**
     * 下载资源库中的场景
     * @param projectName
     * @param sceneId
     * @param parentCode
     */
    Restful<?> downloadFromBase(String projectName, String sceneId, String parentCode);
}
