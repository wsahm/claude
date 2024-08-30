package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;

import java.io.File;
import java.util.List;

public interface SceneUnitService {

    Restful create(AddDto addDto);

    Restful delete(String projectName, String code);

    Restful save(SceneUnitDto sceneUnitDto);

    Restful get(String projectName, String code);

    Restful getRef(String projectName, String code);

    Restful rename(String projectName, String code, String name);

    Restful<File> zipHpk(String filename, List<String> codes);

    Restful<List<SceneMetadata>> findAll();

    Restful<?> saveToBaseSource(String filename, List<String> split);
}
