package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitSaveDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.OmlService;
import com.sunsheen.mom.generate.service.SceneUnitService;
import com.sunsheen.mom.generate.service.TaskService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@Service
public class SceneUnitServiceImpl implements SceneUnitService {

    private final GlobalProperties globalProperties;

    private final TaskService taskService;

    private final OmlService omlService;

    private final String rootPath;

    public SceneUnitServiceImpl(GlobalProperties globalProperties, TaskService taskService, OmlService omlService) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
        this.omlService = omlService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful create(AddDto addDto) {
        String projectName = addDto.getProjectName();
        String name = addDto.getName();
        String code = addDto.getCode();
        //新建场景单元的文件和文件夹
        File file = createSceneUnit(projectName, addDto.getParentCode(), code);
        //将信息写入场景单元文件
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        SceneUnitMetadata.Reference reference = new SceneUnitMetadata.Reference();
        reference.setBelong(addDto.getParentCode());
        SceneUnitMetadata sn = new SceneUnitMetadata();
        sn.setMeta(meta);
        sn.setReference(reference);
        sn.setSource(new SceneUnitMetadata.Source());
        FileUtil.writeString(JSON.toJSONString(sn), file, CharsetUtil.CHARSET_UTF_8);
        //写入.oml文件
        omlService.add(projectName, code, name, addDto.getParentCode());
        return Restful.builder().msg("场景单元[" + name + "]新建成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        OmlMetadata.Reference ref = omlService.get(projectName, code);
        String sceneCode = ref.getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, code).toFile();
        //删文件
        FileUtil.del(file);
        //删除.oml文件内容
        OmlMetadata.Reference reference = omlService.delete(projectName, code);
        return Restful.builder().msg("场景单元[" + reference.getName() + "]删除成功").build();
    }

    @Override
    public Restful save(SceneUnitSaveDto sceneUnitSaveDto) {
        String projectName = sceneUnitSaveDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }

        //通知任务面板
        taskService.addTask(projectName, sceneUnitSaveDto.getSceneUnit());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful get(String projectName, String code) {

        return Restful.builder().msg("读取场景单元内容成功").build();
    }

    /**
     * 创建场景目录和文件
     *
     * @return 场景单元.unit.info文件
     */
    private File createSceneUnit(String projectName, String sceneCode, String sceneUnitCode) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                sceneUnitCode, sceneUnitCode + ProjectConstants.SUFFIX_UNIT_INFO).toFile();
        //创建场景文件夹
        FileUtil.mkParentDirs(file);
        //创建场景文件
        try {
            file.createNewFile();
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
